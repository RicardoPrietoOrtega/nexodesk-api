package com.ricardoprieto.nexodesk.usuarios.aplicacion;

import java.time.Instant;
import java.util.UUID;

import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;

/**
 * Información segura devuelta después de crear un usuario.
 */
public record CrearUsuarioResultado(
        UUID id,
        String nombre,
        String correo,
        RolUsuario rol,
        boolean activo,
        Instant creadoEn) {

    /**
     * Construye un resultado seguro a partir de la entidad persistida.
     */
    public static CrearUsuarioResultado desde(Usuario usuario) {
        return new CrearUsuarioResultado(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getCreadoEn());
    }
}
