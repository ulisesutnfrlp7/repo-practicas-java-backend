package com.ulises.rrhh.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ulises.rrhh.dto.PuestoRequest;
import com.ulises.rrhh.dto.PuestoResponse;
import com.ulises.rrhh.service.PuestoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/puestos")
public class PuestoController {

    private final PuestoService service;

    public PuestoController(PuestoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PuestoResponse>> listar(
            @RequestParam(required = false) Long departamentoId) {
        List<PuestoResponse> puestos = departamentoId == null
                ? service.listarTodos()
                : service.listarPorDepartamento(departamentoId);
        return ResponseEntity.ok(puestos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PuestoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PuestoResponse> crear(@Valid @RequestBody PuestoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }
}
