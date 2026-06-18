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
class ClienteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveBloquearExclusaoDeClienteComPedidosVinculados() throws Exception {
        ClienteRequestDTO clienteDto = new ClienteRequestDTO("Paula Mendes", "paula.mendes@email.com", "(61) 98888-0000");
        String respostaCliente = mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long clienteId = objectMapper.readTree(respostaCliente).get("id").asLong();

        ProdutoRequestDTO produtoDto = new ProdutoRequestDTO("Cadeira Gamer", "Cadeira ergonômica", new BigDecimal("899.90"), 5);
        String respostaProduto = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produtoDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long produtoId = objectMapper.readTree(respostaProduto).get("id").asLong();

        PedidoRequestDTO pedidoDto = new PedidoRequestDTO(clienteId, List.of(new ItemPedidoRequestDTO(produtoId, 1)));
        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pedidoDto)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/clientes/" + clienteId))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("pedidos vinculados")));
    }

    @Test
    void deveRetornarNotFoundParaClienteInexistente() throws Exception {
        mockMvc.perform(get("/api/clientes/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
