package com.ingredientstorage.storageApi.service;

import com.ingredientstorage.storageApi.dto.IngredienteRequest;
import com.ingredientstorage.storageApi.dto.IngredienteResponse;
import com.ingredientstorage.storageApi.dto.RetiradaRequest;
import com.ingredientstorage.storageApi.dto.VolumeResponse;
import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.entity.Ingrediente;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.enums.TipoOperacao;
import com.ingredientstorage.storageApi.exception.ConflictException;
import com.ingredientstorage.storageApi.exception.RecursoNaoEncontradoException;
import com.ingredientstorage.storageApi.exception.RegraDeNegocioException;
import com.ingredientstorage.storageApi.repository.CompartimentoRepository;
import com.ingredientstorage.storageApi.repository.HistoricoMovimentacaoRepository;
import com.ingredientstorage.storageApi.repository.IngredienteRepository;
import com.ingredientstorage.storageApi.validation.CompartimentoValidator;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IngredienteServiceTest {

    @Mock
    private IngredienteRepository ingredienteRepository;

    @Mock
    private CompartimentoRepository compartimentoRepository;

    @Mock
    private HistoricoMovimentacaoRepository historicoMovimentacaoRepository;

    @Mock
    private CompartimentoValidator compartimentoValidator;

    @Mock
    private TransactionTemplate transactionTemplate;

    @InjectMocks
    private IngredienteService ingredienteService;

    @Captor
    private ArgumentCaptor<Ingrediente> ingredienteCaptor;

    private Compartimento compartimento;
    private IngredienteRequest request;
    private Ingrediente ingrediente;

    @BeforeEach
    void setUp() {
        lenient().when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(mock(TransactionStatus.class));
        });

        compartimento = new Compartimento();
        compartimento.setId(1L);
        compartimento.setNome("C1");
        compartimento.setQuantidadeAtual(0.0);

        request = new IngredienteRequest();
        request.setNome("Arroz");
        request.setTipo(TipoIngrediente.SECOS);
        request.setQuantidade(10.0);
        request.setCompartimentoId(1L);
        request.setResponsavel("Chef");

        ingrediente = new Ingrediente();
        ingrediente.setId(1L);
        ingrediente.setNome("Arroz");
        ingrediente.setTipo(TipoIngrediente.SECOS);
        ingrediente.setQuantidade(10.0);
        ingrediente.setResponsavel("Chef");
        ingrediente.setDataCadastro(LocalDateTime.now());
        ingrediente.setCompartimento(compartimento);
    }

    @Test
    void cadastrar_deveRetornarResponse_quandoSucesso() {
        when(compartimentoRepository.findById(1L)).thenReturn(Optional.of(compartimento));
        when(ingredienteRepository.save(any(Ingrediente.class))).thenReturn(ingrediente);

        IngredienteResponse response = ingredienteService.cadastrar(request);

        assertNotNull(response);
        assertEquals("Arroz", response.nome());
        assertEquals(TipoIngrediente.SECOS, response.tipo());
        assertEquals(10.0, response.quantidade());
        assertEquals("Chef", response.responsavel());
        assertEquals(1L, response.compartimentoId());

        verify(compartimentoValidator).validarTipoUnico(compartimento, request.getTipo());
        verify(compartimentoValidator).validarCapacidade(compartimento, request.getTipo(), request.getQuantidade());
        verify(compartimentoValidator).validarTrocaTipoPorData(compartimento, request.getTipo());
        verify(compartimentoRepository).save(compartimento);
        verify(historicoMovimentacaoRepository).save(any());
    }

    @Test
    void cadastrar_deveLancarExcecao_quandoCompartimentoNaoEncontrado() {
        when(compartimentoRepository.findById(99L)).thenReturn(Optional.empty());
        request.setCompartimentoId(99L);

        assertThrows(RecursoNaoEncontradoException.class,
                () -> ingredienteService.cadastrar(request));

        verify(ingredienteRepository, never()).save(any());
        verify(historicoMovimentacaoRepository, never()).save(any());
    }

    @Test
    void cadastrar_deveLancarExcecao_quandoValidacaoRejeitada() {
        when(compartimentoRepository.findById(1L)).thenReturn(Optional.of(compartimento));
        doThrow(new RegraDeNegocioException("Capacidade insuficiente"))
                .when(compartimentoValidator).validarCapacidade(compartimento, request.getTipo(), request.getQuantidade());

        assertThrows(RegraDeNegocioException.class,
                () -> ingredienteService.cadastrar(request));

        verify(ingredienteRepository, never()).save(any());
        verify(historicoMovimentacaoRepository, never()).save(any());
    }

    @Test
    void listarTodos_deveRetornarLista() {
        when(ingredienteRepository.findAll()).thenReturn(List.of(ingrediente));

        List<IngredienteResponse> responses = ingredienteService.listarTodos();

        assertEquals(1, responses.size());
        assertEquals("Arroz", responses.getFirst().nome());
    }

    @Test
    void listarTodos_deveRetornarListaVazia_quandoSemIngredientes() {
        when(ingredienteRepository.findAll()).thenReturn(List.of());

        List<IngredienteResponse> responses = ingredienteService.listarTodos();

        assertTrue(responses.isEmpty());
    }

    @Test
    void buscarPorId_deveRetornarResponse_quandoEncontrado() {
        when(ingredienteRepository.findById(1L)).thenReturn(Optional.of(ingrediente));

        IngredienteResponse response = ingredienteService.buscarPorId(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Arroz", response.nome());
    }

    @Test
    void buscarPorId_deveLancarExcecao_quandoNaoEncontrado() {
        when(ingredienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> ingredienteService.buscarPorId(99L));
    }

    @Test
    void retirar_deveRetornarResponse_quandoSucesso() {
        ingrediente.setQuantidade(10.0);
        when(ingredienteRepository.findById(1L)).thenReturn(Optional.of(ingrediente));
        when(ingredienteRepository.save(any(Ingrediente.class))).thenReturn(ingrediente);

        RetiradaRequest retirada = new RetiradaRequest(3.0, "Chef");
        IngredienteResponse response = ingredienteService.retirar(1L, retirada);

        assertNotNull(response);
        assertEquals(7.0, response.quantidade());

        verify(ingredienteRepository).save(ingredienteCaptor.capture());
        assertEquals(7.0, ingredienteCaptor.getValue().getQuantidade());

        verify(compartimentoRepository).save(compartimento);
        assertEquals(compartimento.getQuantidadeAtual(), -3.0);

        verify(historicoMovimentacaoRepository).save(any());
    }

    @Test
    void retirar_deveLancarExcecao_quandoIngredienteNaoEncontrado() {
        when(ingredienteRepository.findById(99L)).thenReturn(Optional.empty());

        RetiradaRequest retirada = new RetiradaRequest(1.0, "Chef");
        assertThrows(RecursoNaoEncontradoException.class,
                () -> ingredienteService.retirar(99L, retirada));

        verify(historicoMovimentacaoRepository, never()).save(any());
    }

    @Test
    void retirar_deveLancarExcecao_quandoSaldoInsuficiente() {
        ingrediente.setQuantidade(5.0);
        when(ingredienteRepository.findById(1L)).thenReturn(Optional.of(ingrediente));

        RetiradaRequest retirada = new RetiradaRequest(10.0, "Chef");
        assertThrows(RegraDeNegocioException.class,
                () -> ingredienteService.retirar(1L, retirada));

        verify(historicoMovimentacaoRepository, never()).save(any());
    }

    @Test
    void calcularVolumePorTipo_deveRetornarVolumes() {
        Object[] row1 = new Object[]{TipoIngrediente.SECOS, 15.0};
        Object[] row2 = new Object[]{TipoIngrediente.LIQUIDOS, 20.0};
        when(ingredienteRepository.calcularVolumePorTipo()).thenReturn(List.of(row1, row2));

        List<VolumeResponse> volumes = ingredienteService.calcularVolumePorTipo();

        assertEquals(2, volumes.size());
        assertEquals(TipoIngrediente.SECOS, volumes.get(0).tipo());
        assertEquals(15.0, volumes.get(0).total());
        assertEquals(TipoIngrediente.LIQUIDOS, volumes.get(1).tipo());
        assertEquals(20.0, volumes.get(1).total());
    }

    @Test
    void calcularVolumePorTipo_deveRetornarListaVazia_quandoSemDados() {
        when(ingredienteRepository.calcularVolumePorTipo()).thenReturn(List.of());

        List<VolumeResponse> volumes = ingredienteService.calcularVolumePorTipo();

        assertTrue(volumes.isEmpty());
    }

    @Test
    void cadastrar_deveLancarConflictException_quandoOptimisticLockExaustos() {
        when(compartimentoRepository.findById(1L)).thenReturn(Optional.of(compartimento));
        doThrow(new OptimisticLockException("versao mismatch"))
                .when(compartimentoRepository).save(any());

        assertThrows(ConflictException.class,
                () -> ingredienteService.cadastrar(request));

        verify(compartimentoRepository, atMost(3)).save(any());
    }

    @Test
    void retirar_deveLancarConflictException_quandoOptimisticLockExaustos() {
        ingrediente.setQuantidade(10.0);
        when(ingredienteRepository.findById(1L)).thenReturn(Optional.of(ingrediente));
        when(ingredienteRepository.save(any(Ingrediente.class))).thenThrow(new OptimisticLockException("versao mismatch"));

        RetiradaRequest retirada = new RetiradaRequest(3.0, "Chef");
        assertThrows(ConflictException.class,
                () -> ingredienteService.retirar(1L, retirada));

        verify(ingredienteRepository, atMost(3)).save(any());
    }
}
