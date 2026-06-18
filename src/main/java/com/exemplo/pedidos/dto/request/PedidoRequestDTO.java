package com.exemplo.pedidos.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequestDTO(

        @Schema(description = "Id do cliente que está realizando o pedido", example = "1")
        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @Schema(description = "Lista de itens do pedido")
        @NotEmpty(message = "O pedido deve conter ao menos um item")
        @Valid
        List<ItemPedidoRequestDTO> itens
) {}
