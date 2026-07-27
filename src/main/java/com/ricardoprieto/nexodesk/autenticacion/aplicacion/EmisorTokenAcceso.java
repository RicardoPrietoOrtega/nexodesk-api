package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.util.UUID;

import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

/**
 * Define la operación para emitir un token de acceso.
 */
public interface EmisorTokenAcceso {

    TokenAcceso emitir(
            UUID usuarioId,
            String correo,
            RolUsuario rol);
}
