package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.autenticacion.dominio.SesionAcceso;
import com.ricardoprieto.nexodesk.autenticacion.infraestructura.persistencia.SesionAccesoRepository;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;
import com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia.UsuarioRepository;

/**
 * Registra las sesiones correspondientes a los JWT emitidos.
 */
@Service
public class RegistrarSesionAccesoService {

    private final SesionAccesoRepository sesionAccesoRepository;
    private final UsuarioRepository usuarioRepository;

    public RegistrarSesionAccesoService(
            SesionAccesoRepository sesionAccesoRepository,
            UsuarioRepository usuarioRepository) {

        this.sesionAccesoRepository = sesionAccesoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Guarda la sesión sin almacenar el JWT completo.
     */
    @Transactional
    public void registrar(
            UUID usuarioId,
            TokenAcceso tokenAcceso) {

        Objects.requireNonNull(
                usuarioId,
                "El identificador del usuario es obligatorio");

        Objects.requireNonNull(
                tokenAcceso,
                "El token de acceso es obligatorio");

        Usuario usuario = usuarioRepository
                .findById(usuarioId)
                .orElseThrow(() -> new IllegalStateException(
                        "El usuario autenticado no existe"));

        SesionAcceso sesion = new SesionAcceso(
                tokenAcceso.jti(),
                usuario,
                tokenAcceso.emitidoEn(),
                tokenAcceso.expiraEn());

        sesionAccesoRepository.saveAndFlush(sesion);
    }
}
