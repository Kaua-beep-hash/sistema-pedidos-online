package com.exemplo.pedidos.service;

import com.exemplo.pedidos.dto.request.ProdutoRequestDTO;
import com.exemplo.pedidos.dto.response.ProdutoResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProdutoService {
    ProdutoResponseDTO criar(ProdutoRequestDTO dto);
    ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto);
    ProdutoResponseDTO buscarPorId(Long id);
    Page<ProdutoResponseDTO> listar(String nome, Pageable pageable);
    void remover(Long id);
}
