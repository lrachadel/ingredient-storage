package com.ingredientstorage.storageApi.config;

import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.repository.CompartimentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CompartimentoRepository compartimentoRepository;

    @Override
    public void run(String... args) {
        if (compartimentoRepository.count() == 0) {
            for (int i = 1; i <= 5; i++) {
                Compartimento c = new Compartimento();
                c.setNome("C" + i);
                c.setQuantidadeAtual(0.0);
                compartimentoRepository.save(c);
            }
        }
    }
}
