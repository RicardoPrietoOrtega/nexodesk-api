package com.ricardoprieto.nexodesk.autenticacion.infraestructura.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Cuerpo HTTP requerido para validar credenciales.
 */
public record IniciarSesionSolicitud(

        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo debe tener un formato válido") String correo,

        @NotBlank(message = "La contraseña es obligatoria") String contrasena) {

    /**
     * Elimina únicamente los espacios externos del correo.
     */
    public IniciarSesionSolicitud {
        if (correo != null) {
            correo = correo.trim();
        }
    }
}
