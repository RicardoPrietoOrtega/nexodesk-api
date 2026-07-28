package com.ricardoprieto.nexodesk.autenticacion.infraestructura.web;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioComando;
import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioResultado;
import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioService;
import com.ricardoprieto.nexodesk.autenticacion.aplicacion.CerrarSesionService;

import jakarta.validation.Valid;

/**
 * Expone las operaciones HTTP relacionadas con la autenticación.
 */
@RestController
@RequestMapping("/api/v1/autenticacion")
public class AutenticacionController {

    private final AutenticarUsuarioService autenticarUsuarioService;
    private final CerrarSesionService cerrarSesionService;

    public AutenticacionController(
            AutenticarUsuarioService autenticarUsuarioService,
            CerrarSesionService cerrarSesionService) {

        this.autenticarUsuarioService = autenticarUsuarioService;
        this.cerrarSesionService = cerrarSesionService;
    }

    /**
     * Valida las credenciales y devuelve la identidad segura del usuario.
     */
    @PostMapping("/iniciar-sesion")
    public ResponseEntity<IniciarSesionRespuesta> iniciarSesion(
            @Valid @RequestBody IniciarSesionSolicitud solicitud) {

        AutenticarUsuarioComando comando = new AutenticarUsuarioComando(
                solicitud.correo(),
                solicitud.contrasena());

        AutenticarUsuarioResultado resultado = autenticarUsuarioService.autenticar(comando);

        return ResponseEntity.ok(
                IniciarSesionRespuesta.desde(resultado));
    }

    @PostMapping("/cerrar-sesion")
    public ResponseEntity<Void> cerrarSesion(
            @AuthenticationPrincipal Jwt jwt) {
        UUID jti = UUID.fromString(jwt.getId());

        UUID usuarioId = UUID.fromString(jwt.getClaimAsString("usuarioId"));

        cerrarSesionService.cerrar(jti, usuarioId);

        return ResponseEntity.noContent().build();
    }

}
