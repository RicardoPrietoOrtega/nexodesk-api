package com.ricardoprieto.nexodesk.autenticacion.infraestructura.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioComando;
import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioResultado;
import com.ricardoprieto.nexodesk.autenticacion.aplicacion.AutenticarUsuarioService;

import jakarta.validation.Valid;

/**
 * Expone las operaciones HTTP relacionadas con la autenticación.
 */
@RestController
@RequestMapping("/api/v1/autenticacion")
public class AutenticacionController {

    private final AutenticarUsuarioService autenticarUsuarioService;

    public AutenticacionController(
            AutenticarUsuarioService autenticarUsuarioService) {

        this.autenticarUsuarioService = autenticarUsuarioService;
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
}
