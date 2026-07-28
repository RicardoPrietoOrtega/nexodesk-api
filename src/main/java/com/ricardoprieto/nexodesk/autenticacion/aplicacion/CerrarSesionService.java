package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.autenticacion.dominio.SesionAcceso;
import com.ricardoprieto.nexodesk.autenticacion.infraestructura.persistencia.SesionAccesoRepository;

@Service
public class CerrarSesionService {

    private final SesionAccesoRepository sesionAccesoRepository;
    private final Clock clock;

    public CerrarSesionService(
            SesionAccesoRepository sesionAccesoRepository,
            Clock clock) {
        this.sesionAccesoRepository = sesionAccesoRepository;
        this.clock = clock;
    }

    @Transactional
    public void cerrar(
            UUID jti,
            UUID usuarioId) {
        Objects.requireNonNull(
                jti,
                "El jti es obligatorio");

        Objects.requireNonNull(
                usuarioId,
                "El identificador del usuario es obligatorio");

        SesionAcceso sesion = sesionAccesoRepository
                .findByJti(jti)
                .orElseThrow(() -> new IllegalStateException(
                        "La sesión autenticada no existe"));

        if (!sesion.getUsuario().getId().equals(usuarioId)) {
            throw new IllegalStateException(
                    "La sesión no pertenece al usuario autenticado");
        }

        sesion.revocar(clock.instant());

        sesionAccesoRepository.saveAndFlush(sesion);
    }

}
