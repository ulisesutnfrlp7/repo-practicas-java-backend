package com.ulises.rrhh.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EmpleadoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
        String nombre,
        @NotBlank(message = "El apellido es obligatorio.")
        @Size(max = 100, message = "El apellido no puede superar 100 caracteres.")
        String apellido,
        @NotBlank(message = "El DNI es obligatorio.")
        @Pattern(regexp = "\\d{7,8}", message = "El DNI debe contener 7 u 8 digitos.")
        String dni,
        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no tiene un formato valido.")
        @Size(max = 150, message = "El email no puede superar 150 caracteres.")
        String email,
        @NotBlank(message = "El telefono es obligatorio.")
        @Size(max = 30, message = "El telefono no puede superar 30 caracteres.")
        String telefono,
        @NotNull(message = "La fecha de nacimiento es obligatoria.")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
        LocalDate fechaNacimiento,
        @NotNull(message = "La fecha de ingreso es obligatoria.")
        @PastOrPresent(message = "La fecha de ingreso no puede ser futura.")
        LocalDate fechaIngreso,
        @NotNull(message = "El departamento es obligatorio.")
        @Positive(message = "El id del departamento debe ser positivo.")
        Long departamentoId,
        @NotNull(message = "El puesto es obligatorio.")
        @Positive(message = "El id del puesto debe ser positivo.")
        Long puestoId) {
}
