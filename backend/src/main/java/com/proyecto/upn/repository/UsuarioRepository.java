package com.proyecto.upn.repository;

import com.proyecto.upn.entity.Usuario;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface UsuarioRepository 
                extends JpaRepository<Usuario, Long>{

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<Usuario> findByActivo(Boolean activo);

    List<Usuario> findByNombreContainingIgnoreCase(String nombre);

    List<Usuario> findByRolAndActivoTrueOrderByNombreAsc(String rol);    
}