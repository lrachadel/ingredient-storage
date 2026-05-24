package com.ingredientstorage.storageApi.controller;

import com.ingredientstorage.storageApi.dto.IngredienteRequest;
import com.ingredientstorage.storageApi.dto.IngredienteResponse;
import com.ingredientstorage.storageApi.dto.RetiradaRequest;
import com.ingredientstorage.storageApi.dto.VolumeResponse;
import com.ingredientstorage.storageApi.service.IngredienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ingredientes")
@RequiredArgsConstructor
public class IngredienteController {

    private final IngredienteService ingredienteService;

    @PostMapping
    public ResponseEntity<IngredienteResponse> cadastrar(@Valid @RequestBody IngredienteRequest request) {
        IngredienteResponse response = ingredienteService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<IngredienteResponse>> listarTodos() {
        return ResponseEntity.ok(ingredienteService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IngredienteResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ingredienteService.buscarPorId(id));
    }

    @PostMapping("/{id}/retirada")
    public ResponseEntity<IngredienteResponse> retirar(
            @PathVariable Long id,
            @Valid @RequestBody RetiradaRequest request) {
        IngredienteResponse response = ingredienteService.retirar(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/volume")
    public ResponseEntity<List<VolumeResponse>> calcularVolume() {
        return ResponseEntity.ok(ingredienteService.calcularVolumePorTipo());
    }
}
