package com.ulises.rrhh.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ulises.rrhh.dto.PuestoRequest;
import com.ulises.rrhh.dto.PuestoResponse;
import com.ulises.rrhh.exception.PuestoNoEncontradoException;
import com.ulises.rrhh.exception.RecursoDuplicadoException;
import com.ulises.rrhh.exception.ReglaNegocioException;
import com.ulises.rrhh.model.Departamento;
import com.ulises.rrhh.model.Puesto;
import com.ulises.rrhh.repository.PuestoRepository;
import com.ulises.rrhh.util.DtoMapper;

@Service
@Transactional(readOnly = true)
public class PuestoService {

    private final PuestoRepository repository;
    private final DepartamentoService departamentoService;

    public PuestoService(PuestoRepository repository, DepartamentoService departamentoService) {
        this.repository = repository;
        this.departamentoService = departamentoService;
    }

    public List<PuestoResponse> listarTodos() {
        return repository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    public List<PuestoResponse> listarPorDepartamento(Long departamentoId) {
        departamentoService.obtenerPorId(departamentoId);
        return repository.findByDepartamentoId(departamentoId).stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    public PuestoResponse obtenerPorId(Long id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    public Puesto buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PuestoNoEncontradoException(id));
    }

    public Puesto buscarActivo(Long id) {
        Puesto puesto = buscarEntidad(id);
        if (!puesto.isActivo()) {
            throw new ReglaNegocioException("El puesto con id " + id + " esta inactivo.");
        }
        return puesto;
    }

    @Transactional
    public PuestoResponse crear(PuestoRequest request) {
        String nombre = request.nombre().trim();
        if (repository.existsByNombreIgnoreCaseAndDepartamentoId(nombre, request.departamentoId())) {
            throw new RecursoDuplicadoException("Ya existe ese puesto en el departamento indicado.");
        }

        Departamento departamento = departamentoService.buscarActivo(request.departamentoId());
        Puesto puesto = new Puesto(
                nombre,
                request.descripcion() == null ? null : request.descripcion().trim(),
                request.nivel().trim(),
                departamento);
        return DtoMapper.toResponse(repository.save(puesto));
    }
}
