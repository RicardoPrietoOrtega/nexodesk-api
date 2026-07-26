package com.ricardoprieto.nexodesk.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configura los componentes relacionados con la seguridad.
 */
@Configuration(proxyBeanMethods = false)
public class SeguridadConfiguration {

    /**
     * Codifica las contraseñas antes de almacenarlas.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
