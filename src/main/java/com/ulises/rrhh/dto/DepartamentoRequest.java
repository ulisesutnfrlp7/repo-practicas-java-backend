package com.ulises.rrhh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartamentoRequest(
        @NotBlank(message = "El nombre del departamento es obligatorio.")
        @Size(max = 100, message = "El nombre del departamento no puede superar 100 caracteres.")
        String nombre,
        @Size(max = 500, message = "La descripcion no puede superar 500 caracteres.")
        String descripcion) {
}
