package com.ricardoprieto.nexodesk.autenticacion.infraestructura.persistencia;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ricardoprieto.nexodesk.autenticacion.dominio.SesionAcceso;

/**
 * Persistencia de las sesiones JWT emitidas.
 */
public interface SesionAccesoRepository
        extends JpaRepository<SesionAcceso, UUID> {

    @EntityGraph(attributePaths = "usuario")
    Optional<SesionAcceso> findByJti(UUID jti);
}
