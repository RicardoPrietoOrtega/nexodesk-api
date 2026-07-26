package com.ricardoprieto.nexodesk.usuarios.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.TestcontainersConfiguration;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;
import com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia.UsuarioRepository;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CrearUsuarioServiceTest {

    @Autowired
    private CrearUsuarioService crearUsuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void debeCrearUnUsuarioActivoYDevolverDatosSeguros() {
        CrearUsuarioComando comando = new CrearUsuarioComando(
                "Ricardo Prieto",
                " RICARDO@EJEMPLO.COM ",
                "ContrasenaDePrueba123",
                RolUsuario.SOLICITANTE);

        CrearUsuarioResultado resultado = crearUsuarioService.crear(comando);

        assertThat(resultado.id()).isNotNull();
        assertThat(resultado.nombre())
                .isEqualTo("Ricardo Prieto");
        assertThat(resultado.correo())
                .isEqualTo("ricardo@ejemplo.com");
        assertThat(resultado.rol())
                .isEqualTo(RolUsuario.SOLICITANTE);
        assertThat(resultado.activo()).isTrue();
        assertThat(resultado.creadoEn()).isNotNull();

        assertThat(
                usuarioRepository.findByCorreo(
                        "ricardo@ejemplo.com"))
                .isPresent();
    }

    @Test
    void debeRechazarUnCorreoDuplicadoNormalizado() {
        CrearUsuarioComando primerComando = new CrearUsuarioComando(
                "Primer usuario",
                "usuario@nexodesk.com",
                "PrimeraContrasena123",
                RolUsuario.SOLICITANTE);

        crearUsuarioService.crear(primerComando);

        CrearUsuarioComando segundoComando = new CrearUsuarioComando(
                "Segundo usuario",
                " USUARIO@NEXODESK.COM ",
                "SegundaContrasena123",
                RolUsuario.AGENTE);

        assertThatThrownBy(
                () -> crearUsuarioService.crear(segundoComando))
                .isInstanceOf(
                        CorreoYaRegistradoException.class)
                .hasMessageContaining(
                        "usuario@nexodesk.com");
    }

    @Test
    void debeGuardarLaContrasenaCodificada() {
        String contrasenaOriginal = "ContrasenaSegura123";

        CrearUsuarioComando comando = new CrearUsuarioComando(
                "Usuario seguro",
                "seguro@nexodesk.com",
                contrasenaOriginal,
                RolUsuario.AGENTE);

        CrearUsuarioResultado resultado = crearUsuarioService.crear(comando);

        Usuario usuarioGuardado = usuarioRepository
                .findById(resultado.id())
                .orElseThrow();

        assertThat(usuarioGuardado.getContrasenaHash())
                .isNotEqualTo(contrasenaOriginal);

        assertThat(
                passwordEncoder.matches(
                        contrasenaOriginal,
                        usuarioGuardado.getContrasenaHash()))
                .isTrue();
    }
}
