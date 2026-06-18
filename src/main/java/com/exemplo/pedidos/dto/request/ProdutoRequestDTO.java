package com.exemplo.pedidos.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProdutoRequestDTO(

        @Schema(description = "Nome do produto", example = "Notebook Gamer")
        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @Schema(description = "Descrição do produto", example = "Notebook 16GB RAM, 512GB SSD")
        String descricao,

        @Schema(description = "Preço unitário do produto", example = "4599.90")
        @NotNull(message = "O preço é obrigatório")
        @Positive(message = "O preço deve ser positivo")
        BigDecimal preco,

        @Schema(description = "Quantidade disponível em estoque", example = "20")
        @NotNull(message = "A quantidade em estoque é obrigatória")
        @Min(value = 0, message = "A quantidade em estoque não pode ser negativa")
        Integer quantidadeEstoque
) {}
