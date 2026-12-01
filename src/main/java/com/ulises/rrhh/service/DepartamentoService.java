package com.ulises.rrhh.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ulises.rrhh.dto.DepartamentoRequest;
import com.ulises.rrhh.dto.DepartamentoResponse;
import com.ulises.rrhh.exception.DepartamentoNoEncontradoException;
import com.ulises.rrhh.exception.RecursoDuplicadoException;
import com.ulises.rrhh.exception.ReglaNegocioException;
import com.ulises.rrhh.model.Departamento;
import com.ulises.rrhh.repository.DepartamentoRepository;
import com.ulises.rrhh.util.DtoMapper;

@Service
@Transactional(readOnly = true)
public class DepartamentoService {

    private final DepartamentoRepository repository;

    public DepartamentoService(DepartamentoRepository repository) {
        this.repository = repository;
    }

    public List<DepartamentoResponse> listarTodos() {
        return repository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    public DepartamentoResponse obtenerPorId(Long id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    public Departamento buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DepartamentoNoEncontradoException(id));
    }

    public Departamento buscarActivo(Long id) {
        Departamento departamento = buscarEntidad(id);
        if (!departamento.isActivo()) {
            throw new ReglaNegocioException("El departamento con id " + id + " esta inactivo.");
        }
        return departamento;
    }

    @Transactional
    public DepartamentoResponse crear(DepartamentoRequest request) {
        String nombre = normalizar(request.nombre());
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new RecursoDuplicadoException("Ya existe un departamento con ese nombre.");
        }

        Departamento departamento = new Departamento(nombre, normalizarOpcional(request.descripcion()));
        return DtoMapper.toResponse(repository.save(departamento));
    }

    private String normalizar(String valor) {
        return valor.trim();
    }

    private String normalizarOpcional(String valor) {
        return valor == null ? null : valor.trim();
    }
}
