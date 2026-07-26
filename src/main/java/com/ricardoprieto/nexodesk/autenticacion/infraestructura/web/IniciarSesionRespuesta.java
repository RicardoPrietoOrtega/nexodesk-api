package com.ricardoprieto.nexodesk.autenticacion.infraestructura.web;

import java.util.UUID;

import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioResultado;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

/**
 * Identidad segura devuelta después de validar las credenciales.
 */
public record IniciarSesionRespuesta(
        UUID usuarioId,
        String correo,
        RolUsuario rol) {

    public static IniciarSesionRespuesta desde(
            AutenticarUsuarioResultado resultado) {

        return new IniciarSesionRespuesta(
                resultado.usuarioId(),
                resultado.correo(),
                resultado.rol());
    }
}
