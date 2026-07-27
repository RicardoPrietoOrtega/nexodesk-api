package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import java.time.Duration;
import java.util.Objects;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades utilizadas para emitir y validar tokens JWT.
 */
@ConfigurationProperties(prefix = "nexodesk.seguridad.jwt")
public record JwtPropiedades(
        String secretoBase64,
        String emisor,
        Duration duracion) {

    public JwtPropiedades {
        secretoBase64 = validarTexto(
                secretoBase64,
                "El secreto JWT es obligatorio");

        emisor = validarTexto(
                emisor,
                "El emisor JWT es obligatorio");

        Objects.requireNonNull(
                duracion,
                "La duración del JWT es obligatoria");

        if (duracion.isZero() || duracion.isNegative()) {
            throw new IllegalArgumentException(
                    "La duración del JWT debe ser positiva");
        }
    }

    private static String validarTexto(
            String valor,
            String mensaje) {

        Objects.requireNonNull(valor, mensaje);

        String valorLimpio = valor.trim();

        if (valorLimpio.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }

        return valorLimpio;
    }
}
