package com.ingredientstorage.storageApi.config;

import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.repository.CompartimentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private CompartimentoRepository compartimentoRepository;

    @InjectMocks
    private DataInitializer dataInitializer;

    @Test
    void run_deveCriar5Compartimentos_quandoBancoVazio() {
        when(compartimentoRepository.count()).thenReturn(0L);

        dataInitializer.run();

        verify(compartimentoRepository, times(5)).save(any(Compartimento.class));
    }

    @Test
    void run_naoDeveCriarCompartimentos_quandoBancoPossuiDados() {
        when(compartimentoRepository.count()).thenReturn(3L);

        dataInitializer.run();

        verify(compartimentoRepository, never()).save(any());
    }
}
