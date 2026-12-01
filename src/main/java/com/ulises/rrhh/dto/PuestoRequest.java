package com.ulises.rrhh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PuestoRequest(
        @NotBlank(message = "El nombre del puesto es obligatorio.")
        @Size(max = 100, message = "El nombre del puesto no puede superar 100 caracteres.")
        String nombre,
        @Size(max = 500, message = "La descripcion no puede superar 500 caracteres.")
        String descripcion,
        @NotBlank(message = "El nivel es obligatorio.")
        @Size(max = 50, message = "El nivel no puede superar 50 caracteres.")
        String nivel,
        @NotNull(message = "El departamento es obligatorio.")
        @Positive(message = "El id del departamento debe ser positivo.")
        Long departamentoId) {
}
