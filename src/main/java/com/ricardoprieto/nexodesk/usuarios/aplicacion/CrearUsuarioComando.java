package com.ricardoprieto.nexodesk.usuarios.aplicacion;

import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

/**
 * Datos necesarios para solicitar la creación de un usuario.
 */
public record CrearUsuarioComando(
        String nombre,
        String correo,
        String contrasena,
        RolUsuario rol) {
}
