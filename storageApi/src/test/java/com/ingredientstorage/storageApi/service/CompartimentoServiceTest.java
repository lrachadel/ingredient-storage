package com.ingredientstorage.storageApi.service;

import com.ingredientstorage.storageApi.dto.CompartimentoDisponivelResponse;
import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.repository.CompartimentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompartimentoServiceTest {

    @Mock
    private CompartimentoRepository compartimentoRepository;

    @InjectMocks
    private CompartimentoService compartimentoService;

    private Compartimento c1;
    private Compartimento c2;

    @BeforeEach
    void setUp() {
        c1 = new Compartimento();
        c1.setId(1L);
        c1.setNome("C1");
        c1.setTipoAtual(TipoIngrediente.SECOS);
        c1.setQuantidadeAtual(50.0);

        c2 = new Compartimento();
        c2.setId(2L);
        c2.setNome("C2");
        c2.setTipoAtual(null);
        c2.setQuantidadeAtual(0.0);
    }

    @Test
    void listarDisponiveis_deveRetornarCompartimentos_quandoHaEspaco() {
        when(compartimentoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CompartimentoDisponivelResponse> responses = compartimentoService.listarDisponiveis(
                TipoIngrediente.SECOS, 100.0);

        assertEquals(2, responses.size());
    }

    @Test
    void listarDisponiveis_deveFiltrar_quandoTipoDiferente() {
        when(compartimentoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CompartimentoDisponivelResponse> responses = compartimentoService.listarDisponiveis(
                TipoIngrediente.LIQUIDOS, 100.0);

        assertEquals(1, responses.size());
        assertNull(responses.getFirst().tipoAtual());
    }

    @Test
    void listarDisponiveis_deveRetornarListaVazia_quandoSemEspaco() {
        Compartimento cheio = new Compartimento();
        cheio.setId(3L);
        cheio.setNome("C3");
        cheio.setTipoAtual(TipoIngrediente.SECOS);
        cheio.setQuantidadeAtual(600.0);

        when(compartimentoRepository.findAll()).thenReturn(List.of(cheio));

        List<CompartimentoDisponivelResponse> responses = compartimentoService.listarDisponiveis(
                TipoIngrediente.SECOS, 1.0);

        assertTrue(responses.isEmpty());
    }

    @Test
    void listarDisponiveisParaVenda_deveRetornarCompartimentos() {
        c1.setQuantidadeAtual(100.0);
        when(compartimentoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CompartimentoDisponivelResponse> responses = compartimentoService.listarDisponiveisParaVenda(
                TipoIngrediente.SECOS);

        assertEquals(1, responses.size());
        assertEquals("C1", responses.getFirst().nome());
    }

    @Test
    void listarDisponiveisParaVenda_deveIgnorar_quandoQuantidadeZero() {
        c1.setQuantidadeAtual(0.0);
        when(compartimentoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CompartimentoDisponivelResponse> responses = compartimentoService.listarDisponiveisParaVenda(
                TipoIngrediente.SECOS);

        assertTrue(responses.isEmpty());
    }

    @Test
    void listarDisponiveisParaVenda_deveIgnorar_quandoTipoDiferente() {
        c1.setQuantidadeAtual(100.0);
        when(compartimentoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CompartimentoDisponivelResponse> responses = compartimentoService.listarDisponiveisParaVenda(
                TipoIngrediente.LIQUIDOS);

        assertTrue(responses.isEmpty());
    }
}
