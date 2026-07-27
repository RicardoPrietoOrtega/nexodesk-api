package com.ricardoprieto.nexodesk.configuracion;

import java.time.Clock;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad.JwtPropiedades;
import com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad.SesionJwtValidator;

/**
 * Configura la firma y validación de los tokens JWT.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtPropiedades.class)
public class JwtConfiguration {

    private static final int LONGITUD_MINIMA_CLAVE_BYTES = 32;

    /**
     * Construye la clave HMAC a partir del secreto Base64 externo.
     */
    @Bean
    SecretKey jwtSecretKey(JwtPropiedades propiedades) {
        byte[] claveDecodificada;

        try {
            claveDecodificada = Base64.getDecoder()
                    .decode(propiedades.secretoBase64());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "El secreto JWT no contiene Base64 válido",
                    exception);
        }

        if (claveDecodificada.length < LONGITUD_MINIMA_CLAVE_BYTES) {

            throw new IllegalStateException(
                    "El secreto JWT debe contener al menos 256 bits");
        }

        return new SecretKeySpec(
                claveDecodificada,
                "HmacSHA256");
    }

    /**
     * Firma nuevos JWT mediante HS256.
     */
    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return NimbusJwtEncoder
                .withSecretKey(jwtSecretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Verifica la firma, fechas y emisor de los JWT recibidos.
     */
    @Bean
    JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            JwtPropiedades propiedades,
            SesionJwtValidator sesionJwtValidator) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> validacionPredeterminada = JwtValidators.createDefaultWithIssuer(
                propiedades.emisor());

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        validacionPredeterminada,
                        sesionJwtValidator));

        return decoder;
    }

    /**
     * Convierte el rol incluido en el JWT en una autoridad de Spring Security.
     */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("rol");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter);

        return authenticationConverter;
    }

    /**
     * Proporciona un reloj UTC reemplazable durante las pruebas.
     */
    @Bean
    Clock jwtClock() {
        return Clock.systemUTC();
    }

}
