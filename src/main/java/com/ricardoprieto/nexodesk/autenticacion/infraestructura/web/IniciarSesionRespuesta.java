package com.ricardoprieto.nexodesk.autenticacion.infraestructura.web;

import java.time.Instant;
import java.util.UUID;

import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioResultado;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

/**
 * Sesión de acceso emitida después de validar las credenciales.
 */
public record IniciarSesionRespuesta(
        String token,
        String tipoToken,
        Instant expiraEn,
        UUID usuarioId,
        String correo,
        RolUsuario rol) {

    public static IniciarSesionRespuesta desde(
            AutenticarUsuarioResultado resultado) {

        return new IniciarSesionRespuesta(
                resultado.token(),
                resultado.tipoToken(),
                resultado.expiraEn(),
                resultado.usuarioId(),
                resultado.correo(),
                resultado.rol());
    }
}
