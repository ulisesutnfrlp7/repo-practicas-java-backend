package com.ulises.rrhh.dto;

public record PuestoResponse(
        Long id,
        String nombre,
        String descripcion,
        String nivel,
        Long departamentoId,
        String departamentoNombre,
        boolean activo) {
}
