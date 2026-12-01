package com.ulises.rrhh.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ulises.rrhh.model.Puesto;

public interface PuestoRepository extends JpaRepository<Puesto, Long> {

    List<Puesto> findByDepartamentoId(Long departamentoId);

    boolean existsByNombreIgnoreCaseAndDepartamentoId(String nombre, Long departamentoId);
}
