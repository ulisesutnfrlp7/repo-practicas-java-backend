package com.ulises.rrhh.exception;

public class PuestoNoEncontradoException extends RecursoNoEncontradoException {

    public PuestoNoEncontradoException(Long id) {
        super("No existe un puesto con id " + id + ".");
    }
}
