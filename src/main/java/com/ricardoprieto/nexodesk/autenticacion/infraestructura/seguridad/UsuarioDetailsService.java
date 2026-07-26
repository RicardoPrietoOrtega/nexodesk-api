package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia.UsuarioRepository;

/**
 * Recupera usuarios persistidos para su autenticación.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private static final String CREDENCIALES_INVALIDAS = "Las credenciales proporcionadas no son válidas";

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) {
        String correoNormalizado = normalizarCorreo(correo);

        return usuarioRepository
                .findByCorreo(correoNormalizado)
                .map(UsuarioPrincipal::new)
                .orElseThrow(
                        () -> new UsernameNotFoundException(
                                CREDENCIALES_INVALIDAS));
    }

    private static String normalizarCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new UsernameNotFoundException(
                    CREDENCIALES_INVALIDAS);
        }

        return correo
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}
