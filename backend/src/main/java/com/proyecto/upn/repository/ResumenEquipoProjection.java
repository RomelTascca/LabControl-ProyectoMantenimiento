package com.proyecto.upn.repository;

/** Proyección de una agregación SQL, sin cargar entidades completas. */
public interface ResumenEquipoProjection {
    String getEstado();
    Long getTotal();
}
