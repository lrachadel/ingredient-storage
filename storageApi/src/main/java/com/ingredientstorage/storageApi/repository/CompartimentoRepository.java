package com.ingredientstorage.storageApi.repository;

import com.ingredientstorage.storageApi.entity.Compartimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompartimentoRepository extends JpaRepository<Compartimento, Long> {
}
