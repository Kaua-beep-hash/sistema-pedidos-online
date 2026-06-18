package com.exemplo.pedidos.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequestDTO(

        @Schema(description = "Id do produto a ser pedido", example = "1")
        @NotNull(message = "O produto é obrigatório")
        Long produtoId,

        @Schema(description = "Quantidade do produto", example = "2")
        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "A quantidade mínima é 1")
        Integer quantidade
) {}
