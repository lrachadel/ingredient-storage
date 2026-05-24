package com.ingredientstorage.storageApi.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTestConfig.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void regraDeNegocioException_deveRetornar400() throws Exception {
        mockMvc.perform(post("/test/regra-negocio"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Regra violada"));
    }

    @Test
    void recursoNaoEncontradoException_deveRetornar404() throws Exception {
        mockMvc.perform(post("/test/recurso-nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recurso não encontrado"));
    }

    @Test
    void exceptionGenerica_deveRetornar500() throws Exception {
        mockMvc.perform(post("/test/erro-generico"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Erro interno do servidor"));
    }

    @Test
    void httpMessageNotReadableException_deveRetornar400() throws Exception {
        mockMvc.perform(post("/test/payload-invalido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("nao-e-um-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Payload inválido. Verifique os tipos dos campos."));
    }

    @Test
    void conflictException_deveRetornar409() throws Exception {
        mockMvc.perform(post("/test/conflito"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Conflito de concorrência"));
    }

    @Test
    void methodArgumentNotValidException_deveRetornar400() throws Exception {
        mockMvc.perform(post("/test/erro-validacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"quantidade\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("must not be blank"));
    }

    @Test
    void responseStatusException_deveRetornarStatusDinamico() throws Exception {
        mockMvc.perform(post("/test/response-status"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recurso não encontrado"));
    }
}
