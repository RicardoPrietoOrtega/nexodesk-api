package com.ricardoprieto.nexodesk.autenticacion.aplicacion;

import java.util.Objects;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad.UsuarioPrincipal;

/**
 * Caso de uso encargado de validar las credenciales de un usuario.
 */
@Service
public class AutenticarUsuarioService {

    private final AuthenticationManager authenticationManager;

    public AutenticarUsuarioService(
            AuthenticationManager authenticationManager) {

        this.authenticationManager = authenticationManager;
    }

    /**
     * Autentica al usuario mediante la infraestructura de Spring Security.
     */
    public AutenticarUsuarioResultado autenticar(
            AutenticarUsuarioComando comando) {

        Objects.requireNonNull(
                comando,
                "El comando de autenticación es obligatorio");

        var solicitud = UsernamePasswordAuthenticationToken
                .unauthenticated(
                        comando.correo(),
                        comando.contrasena());

        Authentication authentication = authenticationManager.authenticate(solicitud);

        if (!(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {

            throw new IllegalStateException(
                    "El principal autenticado no es válido");
        }

        return new AutenticarUsuarioResultado(
                principal.getId(),
                principal.getUsername(),
                principal.getRol());
    }
}
