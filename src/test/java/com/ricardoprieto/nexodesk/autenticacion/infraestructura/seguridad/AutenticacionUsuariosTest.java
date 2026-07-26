package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.TestcontainersConfiguration;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioComando;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioResultado;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioService;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;
import com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia.UsuarioRepository;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class AutenticacionUsuariosTest {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CrearUsuarioService crearUsuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void debeAutenticarUnUsuarioActivoConCredencialesCorrectas() {
        CrearUsuarioResultado usuarioCreado = crearUsuario(
                "Administrador",
                "administrador@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.ADMINISTRADOR);

        Authentication resultado = autenticar(
                "administrador@nexodesk.com",
                "ContrasenaSegura123");

        assertThat(resultado.isAuthenticated()).isTrue();
        assertThat(resultado.getPrincipal())
                .isInstanceOf(UsuarioPrincipal.class);

        UsuarioPrincipal principal = (UsuarioPrincipal) resultado.getPrincipal();

        assertThat(principal.getId())
                .isEqualTo(usuarioCreado.id());
        assertThat(principal.getUsername())
                .isEqualTo("administrador@nexodesk.com");
        assertThat(principal.getRol())
                .isEqualTo(RolUsuario.ADMINISTRADOR);
        assertThat(principal.isEnabled()).isTrue();

        assertThat(principal.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMINISTRADOR");
    }

    @Test
    void debeNormalizarElCorreoAntesDeAutenticar() {
        crearUsuario(
                "Agente de soporte",
                "agente@nexodesk.com",
                "ContrasenaAgente123",
                RolUsuario.AGENTE);

        Authentication resultado = autenticar(
                " AGENTE@NEXODESK.COM ",
                "ContrasenaAgente123");

        assertThat(resultado.isAuthenticated()).isTrue();
        assertThat(resultado.getName())
                .isEqualTo("agente@nexodesk.com");
    }

    @Test
    void debeRechazarUnaContrasenaIncorrecta() {
        crearUsuario(
                "Usuario solicitante",
                "solicitante@nexodesk.com",
                "ContrasenaCorrecta123",
                RolUsuario.SOLICITANTE);

        assertThatThrownBy(
                () -> autenticar(
                        "solicitante@nexodesk.com",
                        "ContrasenaIncorrecta123"))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void debeRechazarUnCorreoInexistente() {
        assertThatThrownBy(
                () -> autenticar(
                        "inexistente@nexodesk.com",
                        "CualquierContrasena123"))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void debeRechazarUnUsuarioInactivo() {
        crearUsuario(
                "Usuario inactivo",
                "inactivo@nexodesk.com",
                "ContrasenaInactiva123",
                RolUsuario.SOLICITANTE);

        Usuario usuario = usuarioRepository
                .findByCorreo("inactivo@nexodesk.com")
                .orElseThrow();

        usuario.desactivar();
        usuarioRepository.saveAndFlush(usuario);

        assertThatThrownBy(
                () -> autenticar(
                        "inactivo@nexodesk.com",
                        "ContrasenaInactiva123"))
                .isInstanceOf(DisabledException.class);
    }

    private CrearUsuarioResultado crearUsuario(
            String nombre,
            String correo,
            String contrasena,
            RolUsuario rol) {

        CrearUsuarioComando comando = new CrearUsuarioComando(
                nombre,
                correo,
                contrasena,
                rol);

        return crearUsuarioService.crear(comando);
    }

    private Authentication autenticar(
            String correo,
            String contrasena) {

        var solicitud = UsernamePasswordAuthenticationToken
                .unauthenticated(
                        correo,
                        contrasena);

        return authenticationManager.authenticate(solicitud);
    }
}
