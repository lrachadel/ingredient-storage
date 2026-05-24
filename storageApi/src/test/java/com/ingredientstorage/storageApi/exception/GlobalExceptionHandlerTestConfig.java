package com.ingredientstorage.storageApi.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class GlobalExceptionHandlerTestConfig {

    private record TestePayload(String nome, int quantidade) {}

    private record ValidacaoPayload(@NotBlank String nome, int quantidade) {}

    @PostMapping("/test/regra-negocio")
    public void throwRegraNegocio() {
        throw new RegraDeNegocioException("Regra violada");
    }

    @PostMapping("/test/recurso-nao-encontrado")
    public void throwRecursoNaoEncontrado() {
        throw new RecursoNaoEncontradoException("Recurso não encontrado");
    }

    @PostMapping("/test/conflito")
    public void throwConflito() {
        throw new ConflictException("Conflito de concorrência");
    }

    @PostMapping("/test/erro-generico")
    public void throwGenerico() {
        throw new RuntimeException("Erro inesperado");
    }

    @PostMapping("/test/payload-invalido")
    public void throwPayloadInvalido(@RequestBody TestePayload payload) {
    }

    @PostMapping("/test/erro-validacao")
    public void throwErroValidacao(@Valid @RequestBody ValidacaoPayload payload) {
    }

    @PostMapping("/test/response-status")
    public void throwResponseStatus() {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado");
    }
}
