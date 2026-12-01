package com.ulises.rrhh.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ulises.rrhh.dto.EmpleadoRequest;
import com.ulises.rrhh.dto.EmpleadoResponse;
import com.ulises.rrhh.dto.EmpleadoUpdateRequest;
import com.ulises.rrhh.exception.EmpleadoInactivoException;
import com.ulises.rrhh.exception.EmpleadoNoEncontradoException;
import com.ulises.rrhh.exception.RecursoDuplicadoException;
import com.ulises.rrhh.exception.ReglaNegocioException;
import com.ulises.rrhh.model.Departamento;
import com.ulises.rrhh.model.Empleado;
import com.ulises.rrhh.model.EstadoEmpleado;
import com.ulises.rrhh.model.Puesto;
import com.ulises.rrhh.repository.EmpleadoRepository;
import com.ulises.rrhh.util.DtoMapper;

@Service
@Transactional(readOnly = true)
public class EmpleadoService {

    private final EmpleadoRepository repository;
    private final DepartamentoService departamentoService;
    private final PuestoService puestoService;

    public EmpleadoService(
            EmpleadoRepository repository,
            DepartamentoService departamentoService,
            PuestoService puestoService) {
        this.repository = repository;
        this.departamentoService = departamentoService;
        this.puestoService = puestoService;
    }

    public List<EmpleadoResponse> listarTodos() {
        return repository.findAll().stream()
                .map(DtoMapper::toResponse)
                .toList();
    }

    public EmpleadoResponse obtenerPorId(Long id) {
        return DtoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public EmpleadoResponse crear(EmpleadoRequest request) {
        validarFechas(request.fechaNacimiento(), request.fechaIngreso());
        validarDatosUnicos(request.dni(), request.email());

        Departamento departamento = departamentoService.buscarActivo(request.departamentoId());
        Puesto puesto = obtenerPuestoValido(request.puestoId(), departamento);
        Empleado empleado = new Empleado(
                request.nombre().trim(),
                request.apellido().trim(),
                request.dni().trim(),
                request.email().trim().toLowerCase(),
                request.telefono().trim(),
                request.fechaNacimiento(),
                request.fechaIngreso(),
                departamento,
                puesto);
        return DtoMapper.toResponse(repository.save(empleado));
    }

    @Transactional
    public EmpleadoResponse actualizar(Long id, EmpleadoUpdateRequest request) {
        Empleado empleado = buscarEntidad(id);
        validarEmpleadoActivo(empleado, "No se puede modificar un empleado dado de baja.");
        validarEmailUnicoParaOtroEmpleado(request.email(), id);

        Departamento departamento = departamentoService.buscarActivo(request.departamentoId());
        Puesto puesto = obtenerPuestoValido(request.puestoId(), departamento);

        empleado.setNombre(request.nombre().trim());
        empleado.setApellido(request.apellido().trim());
        empleado.setEmail(request.email().trim().toLowerCase());
        empleado.setTelefono(request.telefono().trim());
        empleado.setDepartamento(departamento);
        empleado.setPuesto(puesto);
        return DtoMapper.toResponse(repository.save(empleado));
    }

    @Transactional
    public void eliminar(Long id) {
        Empleado empleado = buscarEntidad(id);
        validarEmpleadoActivo(empleado, "El empleado ya se encuentra dado de baja.");
        empleado.setEstado(EstadoEmpleado.INACTIVO);
        empleado.setFechaEgreso(LocalDate.now());
        repository.save(empleado);
    }

    private Empleado buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmpleadoNoEncontradoException(id));
    }

    private Puesto obtenerPuestoValido(Long puestoId, Departamento departamento) {
        Puesto puesto = puestoService.buscarActivo(puestoId);
        if (!puesto.getDepartamento().getId().equals(departamento.getId())) {
            throw new ReglaNegocioException("El puesto no pertenece al departamento indicado.");
        }
        if (!puesto.getDepartamento().isActivo()) {
            throw new ReglaNegocioException("El departamento del puesto esta inactivo.");
        }
        return puesto;
    }

    private void validarFechas(LocalDate fechaNacimiento, LocalDate fechaIngreso) {
        if (fechaIngreso.isBefore(fechaNacimiento)) {
            throw new ReglaNegocioException(
                    "La fecha de ingreso no puede ser anterior a la fecha de nacimiento.");
        }
    }

    private void validarDatosUnicos(String dni, String email) {
        String dniNormalizado = dni.trim();
        String emailNormalizado = email.trim();
        if (repository.existsByDni(dniNormalizado)) {
            throw new RecursoDuplicadoException("Ya existe un empleado con ese DNI.");
        }
        if (repository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new RecursoDuplicadoException("Ya existe un empleado con ese email.");
        }
    }

    private void validarEmailUnicoParaOtroEmpleado(String email, Long id) {
        if (repository.existsByEmailIgnoreCaseAndIdNot(email.trim(), id)) {
            throw new RecursoDuplicadoException("Ya existe otro empleado con ese email.");
        }
    }

    private void validarEmpleadoActivo(Empleado empleado, String mensaje) {
        if (empleado.getEstado() == EstadoEmpleado.INACTIVO) {
            throw new EmpleadoInactivoException(mensaje);
        }
    }
}
