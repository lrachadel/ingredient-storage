package com.ingredientstorage.storageApi.repository;

import com.ingredientstorage.storageApi.entity.HistoricoMovimentacao;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoricoMovimentacaoRepository extends JpaRepository<HistoricoMovimentacao, Long> {

    @EntityGraph(attributePaths = "ingrediente")
    List<HistoricoMovimentacao> findAll(Sort sort);
}
