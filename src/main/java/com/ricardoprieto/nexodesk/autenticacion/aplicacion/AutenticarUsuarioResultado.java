package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.time.Instant;
import java.util.UUID;

import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

/**
 * Resultado seguro de una autenticación correcta.
 */
public record AutenticarUsuarioResultado(
        String token,
        String tipoToken,
        Instant expiraEn,
        UUID usuarioId,
        String correo,
        RolUsuario rol) {
}
