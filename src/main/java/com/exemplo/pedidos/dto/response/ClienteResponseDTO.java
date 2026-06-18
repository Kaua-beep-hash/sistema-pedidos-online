package com.exemplo.pedidos.dto.response;

import java.time.LocalDateTime;

public record ClienteResponseDTO(
        Long id,
        String nome,
        String email,
        String telefone,
        LocalDateTime dataCadastro
) {}
