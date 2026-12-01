package com.ulises.rrhh.util;

import com.ulises.rrhh.dto.DepartamentoResponse;
import com.ulises.rrhh.dto.EmpleadoResponse;
import com.ulises.rrhh.dto.PuestoResponse;
import com.ulises.rrhh.model.Departamento;
import com.ulises.rrhh.model.Empleado;
import com.ulises.rrhh.model.Puesto;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static DepartamentoResponse toResponse(Departamento departamento) {
        return new DepartamentoResponse(
                departamento.getId(),
                departamento.getNombre(),
                departamento.getDescripcion(),
                departamento.isActivo());
    }

    public static PuestoResponse toResponse(Puesto puesto) {
        return new PuestoResponse(
                puesto.getId(),
                puesto.getNombre(),
                puesto.getDescripcion(),
                puesto.getNivel(),
                puesto.getDepartamento().getId(),
                puesto.getDepartamento().getNombre(),
                puesto.isActivo());
    }

    public static EmpleadoResponse toResponse(Empleado empleado) {
        return new EmpleadoResponse(
                empleado.getId(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getDni(),
                empleado.getEmail(),
                empleado.getTelefono(),
                empleado.getFechaNacimiento(),
                empleado.getFechaIngreso(),
                empleado.getFechaEgreso(),
                empleado.getEstado(),
                empleado.getDepartamento().getId(),
                empleado.getDepartamento().getNombre(),
                empleado.getPuesto().getId(),
                empleado.getPuesto().getNombre());
    }
}
