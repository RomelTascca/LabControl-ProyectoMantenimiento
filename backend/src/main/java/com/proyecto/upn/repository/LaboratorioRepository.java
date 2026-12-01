package com.proyecto.upn.repository;

import com.proyecto.upn.entity.Laboratorio;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaboratorioRepository
        extends JpaRepository<Laboratorio, Long> {

    Optional<Laboratorio> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}