package com.exemplo.pedidos.controller;

import com.exemplo.pedidos.dto.request.ClienteRequestDTO;
import com.exemplo.pedidos.dto.request.ItemPedidoRequestDTO;
import com.exemplo.pedidos.dto.request.PedidoRequestDTO;
import com.exemplo.pedidos.dto.request.ProdutoRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long criarCliente(String nome, String email) throws Exception {
        ClienteRequestDTO dto = new ClienteRequestDTO(nome, email, "(61) 99999-0000");
        String resposta = mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(resposta).get("id").asLong();
    }

    private Long criarProduto(String nome, BigDecimal preco, int estoque) throws Exception {
        ProdutoRequestDTO dto = new ProdutoRequestDTO(nome, "Descrição de " + nome, preco, estoque);
        String resposta = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(resposta).get("id").asLong();
    }

    @Test
    void deveCriarPedidoComSucesso() throws Exception {
        Long clienteId = criarCliente("Ana Souza", "ana.souza@email.com");
        Long produtoId = criarProduto("Webcam HD", new BigDecimal("199.90"), 10);

        PedidoRequestDTO pedidoDto = new PedidoRequestDTO(clienteId, List.of(new ItemPedidoRequestDTO(produtoId, 2)));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pedidoDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.valorTotal").value(399.80))
                .andExpect(jsonPath("$.itens.length()").value(1));
    }

    @Test
    void deveRetornarErroAoCriarPedidoComEstoqueInsuficiente() throws Exception {
        Long clienteId = criarCliente("Carlos Lima", "carlos.lima@email.com");
        Long produtoId = criarProduto("Monitor 4K", new BigDecimal("1899.90"), 2);

        PedidoRequestDTO pedidoDto = new PedidoRequestDTO(clienteId, List.of(new ItemPedidoRequestDTO(produtoId, 10)));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pedidoDto)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Estoque insuficiente")));
    }

    @Test
    void deveListarPedidosDeFormaPaginada() throws Exception {
        Long clienteId = criarCliente("Fernanda Costa", "fernanda.costa@email.com");
        Long produtoId = criarProduto("Headset Gamer", new BigDecimal("249.90"), 20);

        PedidoRequestDTO pedidoDto = new PedidoRequestDTO(clienteId, List.of(new ItemPedidoRequestDTO(produtoId, 1)));
        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pedidoDto)));

        mockMvc.perform(get("/api/pedidos")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").exists())
                .andExpect(jsonPath("$.size").value(5));
    }
}
