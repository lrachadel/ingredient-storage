package com.ingredientstorage.storageApi.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CompartimentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        String payload = """
                {
                    "nome": "Arroz",
                    "tipo": "SECOS",
                    "quantidade": 10.0,
                    "compartimentoId": 1,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());
    }

    @Test
    void listarDisponiveis_deveRetornar200() throws Exception {
        mockMvc.perform(get("/compartimentos/disponiveis")
                        .param("tipo", "SECOS")
                        .param("quantidade", "5.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void listarDisponiveisParaVenda_deveRetornar200() throws Exception {
        mockMvc.perform(get("/compartimentos/disponiveis-para-venda")
                        .param("tipo", "SECOS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
