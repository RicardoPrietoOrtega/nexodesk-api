package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import java.time.Clock;
import java.util.UUID;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.ricardoprieto.nexodesk.autenticacion.dominio.SesionAcceso;
import com.ricardoprieto.nexodesk.autenticacion.infraestructura.persistencia.SesionAccesoRepository;

/**
 * Comprueba que el JWT corresponda a una sesión registrada y activa.
 */
@Component
public class SesionJwtValidator
        implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2Error TOKEN_INVALIDO = new OAuth2Error(
            "invalid_token",
            "El token no corresponde a una sesión válida",
            null);

    private final SesionAccesoRepository sesionAccesoRepository;
    private final Clock clock;

    public SesionJwtValidator(
            SesionAccesoRepository sesionAccesoRepository,
            Clock clock) {

        this.sesionAccesoRepository = sesionAccesoRepository;
        this.clock = clock;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        UUID jti = convertirUuid(jwt.getId());
        UUID subject = convertirUuid(jwt.getSubject());
        UUID usuarioId = convertirUuid(
                jwt.getClaimAsString("usuarioId"));

        if (jti == null
                || subject == null
                || usuarioId == null
                || !subject.equals(usuarioId)) {

            return fallo();
        }

        SesionAcceso sesion = sesionAccesoRepository
                .findByJti(jti)
                .orElse(null);

        if (sesion == null
                || !sesion.getUsuario().getId().equals(usuarioId)
                || sesion.estaRevocada()
                || sesion.estaExpirada(clock.instant())
                || !sesion.getEmitidoEn().equals(jwt.getIssuedAt())
                || !sesion.getExpiraEn().equals(jwt.getExpiresAt())) {

            return fallo();
        }

        return OAuth2TokenValidatorResult.success();
    }

    private static UUID convertirUuid(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(valor);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static OAuth2TokenValidatorResult fallo() {
        return OAuth2TokenValidatorResult.failure(
                TOKEN_INVALIDO);
    }
}
