package com.ulises.rrhh.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EmpleadoUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
        String nombre,
        @NotBlank(message = "El apellido es obligatorio.")
        @Size(max = 100, message = "El apellido no puede superar 100 caracteres.")
        String apellido,
        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no tiene un formato valido.")
        @Size(max = 150, message = "El email no puede superar 150 caracteres.")
        String email,
        @NotBlank(message = "El telefono es obligatorio.")
        @Size(max = 30, message = "El telefono no puede superar 30 caracteres.")
        String telefono,
        @NotNull(message = "El departamento es obligatorio.")
        @Positive(message = "El id del departamento debe ser positivo.")
        Long departamentoId,
        @NotNull(message = "El puesto es obligatorio.")
        @Positive(message = "El id del puesto debe ser positivo.")
        Long puestoId) {
}
