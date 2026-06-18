package com.exemplo.pedidos.service;

import com.exemplo.pedidos.dto.request.ItemPedidoRequestDTO;
import com.exemplo.pedidos.dto.request.PedidoRequestDTO;
import com.exemplo.pedidos.dto.response.PedidoResponseDTO;
import com.exemplo.pedidos.exception.BusinessException;
import com.exemplo.pedidos.exception.ResourceNotFoundException;
import com.exemplo.pedidos.model.Cliente;
import com.exemplo.pedidos.model.ItemPedido;
import com.exemplo.pedidos.model.Pedido;
import com.exemplo.pedidos.model.Produto;
import com.exemplo.pedidos.model.StatusPedido;
import com.exemplo.pedidos.repository.ClienteRepository;
import com.exemplo.pedidos.repository.PedidoRepository;
import com.exemplo.pedidos.repository.ProdutoRepository;
import com.exemplo.pedidos.service.impl.PedidoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Cliente cliente;
    private Produto produto;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("Maria Silva");
        cliente.setEmail("maria.silva@email.com");

        produto = new Produto();
        produto.setId(1L);
        produto.setNome("Mouse Sem Fio");
        produto.setPreco(new BigDecimal("129.90"));
        produto.setQuantidadeEstoque(10);
    }

    @Test
    void deveCriarPedidoComSucesso() {
        PedidoRequestDTO dto = new PedidoRequestDTO(1L, List.of(new ItemPedidoRequestDTO(1L, 2)));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> {
            Pedido pedido = invocacao.getArgument(0);
            pedido.setId(1L);
            return pedido;
        });

        PedidoResponseDTO resultado = pedidoService.criar(dto);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.status()).isEqualTo(StatusPedido.PENDENTE);
        assertThat(resultado.valorTotal()).isEqualByComparingTo(new BigDecimal("259.80"));
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoComEstoqueInsuficiente() {
        produto.setQuantidadeEstoque(1);
        PedidoRequestDTO dto = new PedidoRequestDTO(1L, List.of(new ItemPedidoRequestDTO(1L, 5)));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        assertThatThrownBy(() -> pedidoService.criar(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Estoque insuficiente");

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoComClienteInexistente() {
        PedidoRequestDTO dto = new PedidoRequestDTO(99L, List.of(new ItemPedidoRequestDTO(1L, 1)));
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.criar(dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deveDebitarEstoqueAoConfirmarPedido() {
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.PENDENTE);

        ItemPedido item = new ItemPedido();
        item.setProduto(produto);
        item.setQuantidade(3);
        item.setPrecoUnitario(produto.getPreco());
        pedido.adicionarItem(item);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedido);

        pedidoService.atualizarStatus(1L, StatusPedido.CONFIRMADO);

        assertThat(produto.getQuantidadeEstoque()).isEqualTo(7);
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CONFIRMADO);
    }

    @Test
    void deveDevolverEstoqueAoCancelarPedidoConfirmado() {
        produto.setQuantidadeEstoque(7);
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.CONFIRMADO);

        ItemPedido item = new ItemPedido();
        item.setProduto(produto);
        item.setQuantidade(3);
        item.setPrecoUnitario(produto.getPreco());
        pedido.adicionarItem(item);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedido);

        pedidoService.atualizarStatus(1L, StatusPedido.CANCELADO);

        assertThat(produto.getQuantidadeEstoque()).isEqualTo(10);
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CANCELADO);
    }
}
