package com.ulises.rrhh.dto;

import java.time.LocalDate;

import com.ulises.rrhh.model.EstadoEmpleado;

public record EmpleadoResponse(
        Long id,
        String nombre,
        String apellido,
        String dni,
        String email,
        String telefono,
        LocalDate fechaNacimiento,
        LocalDate fechaIngreso,
        LocalDate fechaEgreso,
        EstadoEmpleado estado,
        Long departamentoId,
        String departamentoNombre,
        Long puestoId,
        String puestoNombre) {
}
