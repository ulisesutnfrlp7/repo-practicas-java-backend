package com.ulises.rrhh.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ulises.rrhh.model.Departamento;

public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {

    boolean existsByNombreIgnoreCase(String nombre);
}
