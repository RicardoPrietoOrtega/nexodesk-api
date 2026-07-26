package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.util.UUID;

import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

public record AutenticarUsuarioResultado(

        UUID usuarioId,
        String correo,
        RolUsuario rol) {

}
