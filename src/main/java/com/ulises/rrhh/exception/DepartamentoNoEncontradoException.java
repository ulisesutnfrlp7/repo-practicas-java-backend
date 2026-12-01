package com.ulises.rrhh.exception;

public class DepartamentoNoEncontradoException extends RecursoNoEncontradoException {

    public DepartamentoNoEncontradoException(Long id) {
        super("No existe un departamento con id " + id + ".");
    }
}
