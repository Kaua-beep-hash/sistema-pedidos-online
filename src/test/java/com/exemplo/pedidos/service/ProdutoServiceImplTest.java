package com.exemplo.pedidos.service;

import com.exemplo.pedidos.dto.request.ProdutoRequestDTO;
import com.exemplo.pedidos.dto.response.ProdutoResponseDTO;
import com.exemplo.pedidos.exception.BusinessException;
import com.exemplo.pedidos.model.Produto;
import com.exemplo.pedidos.repository.ItemPedidoRepository;
import com.exemplo.pedidos.repository.ProdutoRepository;
import com.exemplo.pedidos.service.impl.ProdutoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceImplTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @InjectMocks
    private ProdutoServiceImpl produtoService;

    private Produto produto;

    @BeforeEach
    void setUp() {
        produto = new Produto();
        produto.setId(1L);
        produto.setNome("Notebook Gamer");
        produto.setDescricao("Notebook 16GB RAM");
        produto.setPreco(new BigDecimal("4599.90"));
        produto.setQuantidadeEstoque(15);
    }

    @Test
    void deveCriarProdutoComSucesso() {
        ProdutoRequestDTO dto = new ProdutoRequestDTO("Notebook Gamer", "Notebook 16GB RAM", new BigDecimal("4599.90"), 15);
        when(produtoRepository.save(any(Produto.class))).thenReturn(produto);

        ProdutoResponseDTO resultado = produtoService.criar(dto);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.quantidadeEstoque()).isEqualTo(15);
    }

    @Test
    void deveLancarExcecaoAoRemoverProdutoVinculadoAItemPedido() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(itemPedidoRepository.existsByProdutoId(1L)).thenReturn(true);

        assertThatThrownBy(() -> produtoService.remover(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("vinculado");

        verify(produtoRepository, never()).delete(any());
    }
}
