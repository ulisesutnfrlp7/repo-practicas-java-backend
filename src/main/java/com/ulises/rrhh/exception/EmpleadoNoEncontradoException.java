package com.ulises.rrhh.exception;

public class EmpleadoNoEncontradoException extends RecursoNoEncontradoException {

    public EmpleadoNoEncontradoException(Long id) {
        super("No existe un empleado con id " + id + ".");
    }
}
