package com.exemplo.pedidos.service;

import com.exemplo.pedidos.dto.request.PedidoRequestDTO;
import com.exemplo.pedidos.dto.response.PedidoResponseDTO;
import com.exemplo.pedidos.model.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PedidoService {
    PedidoResponseDTO criar(PedidoRequestDTO dto);
    PedidoResponseDTO buscarPorId(Long id);
    Page<PedidoResponseDTO> listar(StatusPedido status, Long clienteId, Pageable pageable);
    PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus);
    void remover(Long id);
}
