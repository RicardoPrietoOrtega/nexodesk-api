package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.time.Instant;
import java.util.UUID;

/**
 * Token emitido para autenticar solicitudes posteriores.
 */
public record TokenAcceso(
        String valor,
        String tipoToken,
        UUID jti,
        Instant emitidoEn,
        Instant expiraEn) {
}
