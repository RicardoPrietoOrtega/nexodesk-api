package com.ricardoprieto.nexodesk.usuarios.aplicacion;

/**
 * Indica que no puede registrarse un correo porque ya está en uso.
 */
public class CorreoYaRegistradoException extends RuntimeException {

    public CorreoYaRegistradoException(String correo) {
        super("Ya existe un usuario registrado con el correo: " + correo);
    }
}
