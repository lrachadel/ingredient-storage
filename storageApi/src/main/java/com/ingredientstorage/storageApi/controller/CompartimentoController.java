package com.ingredientstorage.storageApi.controller;

import com.ingredientstorage.storageApi.dto.CompartimentoDisponivelResponse;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.service.CompartimentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/compartimentos")
@RequiredArgsConstructor
public class CompartimentoController {

    private final CompartimentoService compartimentoService;

    @GetMapping("/disponiveis")
    public ResponseEntity<List<CompartimentoDisponivelResponse>> listarDisponiveis(
            @RequestParam TipoIngrediente tipo,
            @RequestParam Double quantidade) {
        return ResponseEntity.ok(compartimentoService.listarDisponiveis(tipo, quantidade));
    }

    @GetMapping("/disponiveis-para-venda")
    public ResponseEntity<List<CompartimentoDisponivelResponse>> listarDisponiveisParaVenda(
            @RequestParam TipoIngrediente tipo) {
        return ResponseEntity.ok(compartimentoService.listarDisponiveisParaVenda(tipo));
    }
}
