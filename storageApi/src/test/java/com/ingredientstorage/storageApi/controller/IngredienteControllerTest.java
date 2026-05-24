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
class IngredienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private Long ingredientId;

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

        var result = mockMvc.perform(post("/ingredientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ingredientId = Long.parseLong(json.split("\"id\":")[1].split(",")[0].trim());
    }

    @Test
    void retiradaBemSucedida_deveRetornar200() throws Exception {
        String payload = """
                {
                    "quantidade": 3.0,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes/{id}/retirada", ingredientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(7.0));
    }

    @Test
    void retiradaComIngredienteInexistente_deveRetornar404() throws Exception {
        String payload = """
                {
                    "quantidade": 1.0,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes/{id}/retirada", 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ingrediente não encontrado"));
    }

    @Test
    void retiradaComSaldoInsuficiente_deveRetornar400() throws Exception {
        String payload = """
                {
                    "quantidade": 20.0,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes/{id}/retirada", ingredientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Saldo insuficiente")));
    }

    @Test
    void retiradaComQuantidadeZero_deveRetornar400() throws Exception {
        String payload = """
                {
                    "quantidade": 0,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes/{id}/retirada", ingredientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantidade deve ser positiva"));
    }

    @Test
    void retiradaComQuantidadeNegativa_deveRetornar400() throws Exception {
        String payload = """
                {
                    "quantidade": -5.0,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes/{id}/retirada", ingredientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantidade deve ser positiva"));
    }

    @Test
    void cadastrarIngrediente_deveRetornar201() throws Exception {
        String payload = """
                {
                    "nome": "Feijao",
                    "tipo": "SECOS",
                    "quantidade": 5.0,
                    "compartimentoId": 2,
                    "responsavel": "Chef"
                }
                """;

        mockMvc.perform(post("/ingredientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Feijao"))
                .andExpect(jsonPath("$.quantidade").value(5.0));
    }

    @Test
    void cadastrarIngrediente_comDadosInvalidos_deveRetornar400() throws Exception {
        String payload = """
                {
                    "nome": "",
                    "tipo": "SECOS",
                    "quantidade": -1.0,
                    "compartimentoId": 1,
                    "responsavel": ""
                }
                """;

        mockMvc.perform(post("/ingredientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarIngredientes_deveRetornar200() throws Exception {
        mockMvc.perform(get("/ingredientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void buscarIngredientePorId_deveRetornar200_quandoEncontrado() throws Exception {
        mockMvc.perform(get("/ingredientes/{id}", ingredientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ingredientId))
                .andExpect(jsonPath("$.nome").value("Arroz"));
    }

    @Test
    void buscarIngredientePorId_deveRetornar404_quandoNaoEncontrado() throws Exception {
        mockMvc.perform(get("/ingredientes/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ingrediente não encontrado"));
    }

    @Test
    void calcularVolume_deveRetornar200() throws Exception {
        mockMvc.perform(get("/ingredientes/volume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
