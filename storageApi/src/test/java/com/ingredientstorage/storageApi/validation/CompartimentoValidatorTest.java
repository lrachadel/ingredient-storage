package com.ingredientstorage.storageApi.validation;

import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.exception.RegraDeNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CompartimentoValidatorTest {

    private CompartimentoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CompartimentoValidator();
    }

    @Test
    void validarTipoUnico_deveLancarExcecao_quandoTipoDiferente() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setTipoAtual(TipoIngrediente.SECOS);
        c.setQuantidadeAtual(100.0);
        assertThrows(RegraDeNegocioException.class,
                () -> validator.validarTipoUnico(c, TipoIngrediente.LIQUIDOS));
    }

    @Test
    void validarTipoUnico_naoDeveLancarExcecao_quandoTipoNulo() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setQuantidadeAtual(0.0);
        assertDoesNotThrow(() -> validator.validarTipoUnico(c, TipoIngrediente.SECOS));
    }

    @Test
    void validarTipoUnico_naoDeveLancarExcecao_quandoTipoIgual() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setTipoAtual(TipoIngrediente.SECOS);
        c.setQuantidadeAtual(100.0);
        assertDoesNotThrow(() -> validator.validarTipoUnico(c, TipoIngrediente.SECOS));
    }

    @Test
    void validarCapacidade_deveLancarExcecao_quandoEspacoInsuficiente() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setTipoAtual(TipoIngrediente.SECOS);
        c.setQuantidadeAtual(580.0);
        assertThrows(RegraDeNegocioException.class,
                () -> validator.validarCapacidade(c, TipoIngrediente.SECOS, 50.0));
    }

    @Test
    void validarCapacidade_naoDeveLancarExcecao_quandoEspacoSuficiente() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setTipoAtual(TipoIngrediente.SECOS);
        c.setQuantidadeAtual(100.0);
        assertDoesNotThrow(() -> validator.validarCapacidade(c, TipoIngrediente.SECOS, 500.0));
    }

    @Test
    void validarTrocaTipoPorData_deveLancarExcecao_quandoMesmoDia() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setTipoAtual(TipoIngrediente.SECOS);
        c.setQuantidadeAtual(0.0);
        c.setDataUltimaAtualizacao(LocalDateTime.now());
        assertThrows(RegraDeNegocioException.class,
                () -> validator.validarTrocaTipoPorData(c, TipoIngrediente.LIQUIDOS));
    }

    @Test
    void validarTrocaTipoPorData_naoDeveLancarExcecao_quandoDiaSeguinte() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setTipoAtual(TipoIngrediente.SECOS);
        c.setQuantidadeAtual(0.0);
        c.setDataUltimaAtualizacao(LocalDateTime.now().minusDays(1));
        assertDoesNotThrow(() -> validator.validarTrocaTipoPorData(c, TipoIngrediente.LIQUIDOS));
    }

    @Test
    void validarTrocaTipoPorData_naoDeveLancarExcecao_quandoTipoAtualNulo() {
        Compartimento c = new Compartimento();
        c.setId(1L);
        c.setNome("C1");
        c.setQuantidadeAtual(0.0);
        assertDoesNotThrow(() -> validator.validarTrocaTipoPorData(c, TipoIngrediente.SECOS));
    }
}
