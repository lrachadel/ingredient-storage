package com.ingredientstorage.storageApi.service;

import com.ingredientstorage.storageApi.dto.HistoricoResponse;
import com.ingredientstorage.storageApi.entity.HistoricoMovimentacao;
import com.ingredientstorage.storageApi.entity.Ingrediente;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.enums.TipoOperacao;
import com.ingredientstorage.storageApi.repository.HistoricoMovimentacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoricoServiceTest {

    @Mock
    private HistoricoMovimentacaoRepository historicoMovimentacaoRepository;

    @InjectMocks
    private HistoricoService historicoService;

    private List<HistoricoMovimentacao> historicos;

    @BeforeEach
    void setUp() {
        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setId(1L);
        ingrediente.setNome("Arroz");

        HistoricoMovimentacao h1 = new HistoricoMovimentacao();
        h1.setId(1L);
        h1.setDataHora(LocalDateTime.of(2026, 5, 23, 10, 0));
        h1.setTipoOperacao(TipoOperacao.ENTRADA);
        h1.setQuantidade(10.0);
        h1.setTipoIngrediente(TipoIngrediente.SECOS);
        h1.setResponsavel("Chef");
        h1.setIngrediente(ingrediente);

        HistoricoMovimentacao h2 = new HistoricoMovimentacao();
        h2.setId(2L);
        h2.setDataHora(LocalDateTime.of(2026, 5, 23, 12, 0));
        h2.setTipoOperacao(TipoOperacao.SAIDA);
        h2.setQuantidade(3.0);
        h2.setTipoIngrediente(TipoIngrediente.SECOS);
        h2.setResponsavel("Chef");
        h2.setIngrediente(ingrediente);

        historicos = List.of(h1, h2);
    }

    @Test
    void listar_deveRetornarLista_quandoOrdenacaoPadrao() {
        when(historicoMovimentacaoRepository.findAll(any(Sort.class))).thenReturn(historicos);

        List<HistoricoResponse> responses = historicoService.listar("dataHora", "desc");

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals("Arroz", responses.get(0).ingredienteNome());
        assertEquals(TipoOperacao.ENTRADA, responses.get(0).tipoOperacao());
    }

    @Test
    void listar_deveRetornarLista_quandoOrdenacaoAscendente() {
        when(historicoMovimentacaoRepository.findAll(any(Sort.class))).thenReturn(historicos);

        List<HistoricoResponse> responses = historicoService.listar("dataHora", "asc");

        assertEquals(2, responses.size());
        verify(historicoMovimentacaoRepository).findAll(Sort.by(Sort.Direction.ASC, "dataHora"));
    }

    @Test
    void listar_deveLancarExcecao_quandoCampoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> historicoService.listar("campoInvalido", "desc"));
    }

    @Test
    void listar_deveLancarExcecao_quandoDirecaoInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> historicoService.listar("dataHora", "invalida"));
    }

    @Test
    void listar_deveRetornarListaVazia_quandoSemDados() {
        when(historicoMovimentacaoRepository.findAll(any(Sort.class))).thenReturn(List.of());

        List<HistoricoResponse> responses = historicoService.listar("dataHora", "desc");

        assertTrue(responses.isEmpty());
    }
}
