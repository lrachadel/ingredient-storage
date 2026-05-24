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
class HistoricoControllerTest {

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
    void listarHistorico_deveRetornar200() throws Exception {
        mockMvc.perform(get("/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].tipoOperacao").value("ENTRADA"))
                .andExpect(jsonPath("$[0].quantidade").value(10.0));
    }

    @Test
    void listarHistorico_comOrdenacaoAscendente_deveRetornar200() throws Exception {
        mockMvc.perform(get("/historico")
                        .param("sortBy", "dataHora")
                        .param("order", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void listarHistorico_comCampoInvalido_deveRetornar400() throws Exception {
        mockMvc.perform(get("/historico")
                        .param("sortBy", "invalido")
                        .param("order", "desc"))
                .andExpect(status().isBadRequest());
    }
}
