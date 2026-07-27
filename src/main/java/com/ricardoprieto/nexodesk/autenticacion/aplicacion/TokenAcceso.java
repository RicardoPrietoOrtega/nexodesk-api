package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.time.Instant;

/**
 * Token emitido para autenticar solicitudes posteriores.
 */
public record TokenAcceso(
        String valor,
        String tipoToken,
        Instant expiraEn) {
}
