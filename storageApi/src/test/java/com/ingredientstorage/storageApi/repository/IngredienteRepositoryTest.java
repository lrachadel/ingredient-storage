package com.ingredientstorage.storageApi.repository;

import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.entity.Ingrediente;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class IngredienteRepositoryTest {

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Autowired
    private CompartimentoRepository compartimentoRepository;

    private Compartimento salvarCompartimento(String nome) {
        Compartimento c = new Compartimento();
        c.setNome(nome);
        c.setQuantidadeAtual(0.0);
        return compartimentoRepository.save(c);
    }

    private Ingrediente salvarIngrediente(String nome, TipoIngrediente tipo, double quantidade, Compartimento compartimento) {
        Ingrediente i = new Ingrediente();
        i.setNome(nome);
        i.setTipo(tipo);
        i.setQuantidade(quantidade);
        i.setResponsavel("Chef");
        i.setDataCadastro(LocalDateTime.now());
        i.setCompartimento(compartimento);
        return ingredienteRepository.save(i);
    }

    @Test
    void calcularVolumePorTipo_deveRetornarSomaPorTipo() {
        Compartimento c1 = salvarCompartimento("C1");
        Compartimento c2 = salvarCompartimento("C2");

        salvarIngrediente("Arroz", TipoIngrediente.SECOS, 10.0, c1);
        salvarIngrediente("Feijao", TipoIngrediente.SECOS, 5.0, c1);
        salvarIngrediente("Oleo", TipoIngrediente.LIQUIDOS, 20.0, c2);

        List<Object[]> resultados = ingredienteRepository.calcularVolumePorTipo();

        assertEquals(2, resultados.size());

        for (Object[] row : resultados) {
            TipoIngrediente tipo = (TipoIngrediente) row[0];
            Double total = (Double) row[1];
            if (tipo == TipoIngrediente.SECOS) {
                assertEquals(15.0, total);
            } else if (tipo == TipoIngrediente.LIQUIDOS) {
                assertEquals(20.0, total);
            }
        }
    }

    @Test
    void calcularVolumePorTipo_deveRetornarListaVazia_quandoSemIngredientes() {
        List<Object[]> resultados = ingredienteRepository.calcularVolumePorTipo();

        assertTrue(resultados.isEmpty());
    }
}
