package com.exemplo.pedidos.service;

import com.exemplo.pedidos.dto.request.ClienteRequestDTO;
import com.exemplo.pedidos.dto.response.ClienteResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClienteService {
    ClienteResponseDTO criar(ClienteRequestDTO dto);
    ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto);
    ClienteResponseDTO buscarPorId(Long id);
    Page<ClienteResponseDTO> listar(Pageable pageable);
    void remover(Long id);
}
