package com.exemplo.pedidos.dto.response;

import com.exemplo.pedidos.model.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        Long clienteId,
        String clienteNome,
        LocalDateTime dataPedido,
        StatusPedido status,
        List<ItemPedidoResponseDTO> itens,
        BigDecimal valorTotal
) {}
