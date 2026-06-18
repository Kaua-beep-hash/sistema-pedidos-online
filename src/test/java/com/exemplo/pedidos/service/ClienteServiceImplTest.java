package com.exemplo.pedidos.service;

import com.exemplo.pedidos.dto.request.ClienteRequestDTO;
import com.exemplo.pedidos.dto.response.ClienteResponseDTO;
import com.exemplo.pedidos.exception.BusinessException;
import com.exemplo.pedidos.exception.ResourceNotFoundException;
import com.exemplo.pedidos.model.Cliente;
import com.exemplo.pedidos.repository.ClienteRepository;
import com.exemplo.pedidos.repository.PedidoRepository;
import com.exemplo.pedidos.service.impl.ClienteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("Maria Silva");
        cliente.setEmail("maria.silva@email.com");
        cliente.setTelefone("(61) 99999-0001");
        cliente.setDataCadastro(LocalDateTime.now());
    }

    @Test
    void deveCriarClienteComSucesso() {
        ClienteRequestDTO dto = new ClienteRequestDTO("Maria Silva", "maria.silva@email.com", "(61) 99999-0001");
        when(clienteRepository.existsByEmail(dto.email())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        ClienteResponseDTO resultado = clienteService.criar(dto);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.email()).isEqualTo("maria.silva@email.com");
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void deveLancarExcecaoAoCriarClienteComEmailJaCadastrado() {
        ClienteRequestDTO dto = new ClienteRequestDTO("Maria Silva", "maria.silva@email.com", "(61) 99999-0001");
        when(clienteRepository.existsByEmail(dto.email())).thenReturn(true);

        assertThatThrownBy(() -> clienteService.criar(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("e-mail");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarClienteInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deveLancarExcecaoAoRemoverClienteComPedidosVinculados() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(pedidoRepository.existsByClienteId(1L)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.remover(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("pedidos vinculados");

        verify(clienteRepository, never()).delete(any());
    }
}
