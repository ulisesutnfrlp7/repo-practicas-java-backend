package com.ulises.rrhh.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ulises.rrhh.model.Empleado;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    boolean existsByDni(String dni);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
