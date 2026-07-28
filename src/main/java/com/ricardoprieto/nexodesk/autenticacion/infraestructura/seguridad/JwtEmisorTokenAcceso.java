package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import java.time.temporal.ChronoUnit;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.ricardoprieto.nexodesk.autenticacion.aplicacion.EmisorTokenAcceso;
import com.ricardoprieto.nexodesk.autenticacion.aplicacion.TokenAcceso;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

/**
 * Emite tokens JWT firmados para usuarios autenticados.
 */
@Component
public class JwtEmisorTokenAcceso
        implements EmisorTokenAcceso {

    private static final String TIPO_TOKEN = "Bearer";

    private static final String CLAIM_USUARIO_ID = "usuarioId";

    private static final String CLAIM_CORREO = "correo";

    private static final String CLAIM_ROL = "rol";

    private final JwtEncoder jwtEncoder;
    private final JwtPropiedades propiedades;
    private final Clock clock;

    public JwtEmisorTokenAcceso(
            JwtEncoder jwtEncoder,
            JwtPropiedades propiedades,
            Clock clock) {

        this.jwtEncoder = jwtEncoder;
        this.propiedades = propiedades;
        this.clock = clock;
    }

    @Override
    public TokenAcceso emitir(
            UUID usuarioId,
            String correo,
            RolUsuario rol) {

        Objects.requireNonNull(
                usuarioId,
                "El identificador del usuario es obligatorio");

        Objects.requireNonNull(
                correo,
                "El correo del usuario es obligatorio");

        Objects.requireNonNull(
                rol,
                "El rol del usuario es obligatorio");

        Instant emitidoEn = clock.instant()
                .truncatedTo(ChronoUnit.SECONDS);
        Instant expiraEn = emitidoEn.plus(propiedades.duracion());
        UUID jti = UUID.randomUUID();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(propiedades.emisor())
                .subject(usuarioId.toString())
                .issuedAt(emitidoEn)
                .expiresAt(expiraEn)
                .id(jti.toString())
                .claim(
                        CLAIM_USUARIO_ID,
                        usuarioId.toString())
                .claim(
                        CLAIM_CORREO,
                        correo)
                .claim(
                        CLAIM_ROL,
                        rol.name())
                .build();

        Jwt jwt = jwtEncoder.encode(
                JwtEncoderParameters.from(claims));

        return new TokenAcceso(
                jwt.getTokenValue(),
                TIPO_TOKEN,
                jti,
                emitidoEn,
                expiraEn);
    }
}
