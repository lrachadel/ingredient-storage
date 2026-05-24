package com.ingredientstorage.storageApi.repository;

import com.ingredientstorage.storageApi.entity.Ingrediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    @Query("SELECT i.tipo, SUM(i.quantidade) FROM Ingrediente i GROUP BY i.tipo")
    List<Object[]> calcularVolumePorTipo();
}
