package com.exemplo.pedidos.dto.request;

import com.exemplo.pedidos.model.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequestDTO(

        @Schema(description = "Novo status do pedido", example = "CONFIRMADO")
        @NotNull(message = "O status é obrigatório")
        StatusPedido status
) {}
