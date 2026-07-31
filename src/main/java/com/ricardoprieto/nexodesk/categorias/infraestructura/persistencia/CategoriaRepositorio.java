package com.ricardoprieto.nexodesk.categorias.infraestructura.persistencia;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ricardoprieto.nexodesk.categorias.dominio.Categoria;

public interface CategoriaRepositorio
        extends JpaRepository<Categoria, UUID> {

    Optional<Categoria> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}
