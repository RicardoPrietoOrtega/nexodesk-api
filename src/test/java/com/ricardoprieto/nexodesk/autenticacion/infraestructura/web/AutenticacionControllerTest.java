package com.ricardoprieto.nexodesk.autenticacion.infraestructura.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.TestcontainersConfiguration;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioComando;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioResultado;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioService;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;
import com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class AutenticacionControllerTest {

    private static final String ENDPOINT_INICIAR_SESION = "/api/v1/autenticacion/iniciar-sesion";

    private static final String CREDENCIALES_INVALIDAS = "Las credenciales proporcionadas no son válidas";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CrearUsuarioService crearUsuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void debeValidarCredencialesYDevolverLaIdentidadSegura()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Administrador",
                "administrador@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.ADMINISTRADOR);

        MvcResult resultado = mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": " ADMINISTRADOR@NEXODESK.COM ",
                                  "contrasena": "ContrasenaSegura123"
                                }
                                """))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON),

                        jsonPath("$.usuarioId")
                                .value(usuario.id().toString()),
                        jsonPath("$.correo")
                                .value("administrador@nexodesk.com"),
                        jsonPath("$.rol")
                                .value("ADMINISTRADOR"),

                        jsonPath("$.contrasena").doesNotExist(),
                        jsonPath("$.contrasenaHash").doesNotExist(),
                        jsonPath("$.password").doesNotExist())
                .andReturn();

        assertThat(resultado.getRequest().getSession(false))
                .isNull();

        assertThat(
                resultado.getResponse()
                        .getHeader(HttpHeaders.SET_COOKIE))
                .isNull();
    }

    @Test
    void debeRechazarUnaContrasenaIncorrecta()
            throws Exception {

        crearUsuario(
                "Agente",
                "agente@nexodesk.com",
                "ContrasenaCorrecta123",
                RolUsuario.AGENTE);

        mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "agente@nexodesk.com",
                                  "contrasena": "ContrasenaIncorrecta123"
                                }
                                """))
                .andExpectAll(
                        status().isUnauthorized(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.title")
                                .value("Credenciales inválidas"),
                        jsonPath("$.status").value(401),
                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarUnCorreoInexistente()
            throws Exception {

        mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "inexistente@nexodesk.com",
                                  "contrasena": "CualquierContrasena123"
                                }
                                """))
                .andExpectAll(
                        status().isUnauthorized(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.title")
                                .value("Credenciales inválidas"),
                        jsonPath("$.status").value(401),
                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarUnUsuarioInactivo()
            throws Exception {

        CrearUsuarioResultado usuarioCreado = crearUsuario(
                "Usuario inactivo",
                "inactivo@nexodesk.com",
                "ContrasenaInactiva123",
                RolUsuario.SOLICITANTE);

        Usuario usuario = usuarioRepository
                .findById(usuarioCreado.id())
                .orElseThrow();

        usuario.desactivar();
        usuarioRepository.saveAndFlush(usuario);

        mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "inactivo@nexodesk.com",
                                  "contrasena": "ContrasenaInactiva123"
                                }
                                """))
                .andExpectAll(
                        status().isUnauthorized(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.title")
                                .value("Credenciales inválidas"),
                        jsonPath("$.status").value(401),
                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarCorreoYContrasenaVacios()
            throws Exception {

        mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "   ",
                                  "contrasena": "   "
                                }
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.title")
                                .value("Solicitud inválida"),
                        jsonPath("$.status").value(400),
                        jsonPath("$.detail")
                                .value(
                                        "La solicitud contiene datos inválidos"),
                        jsonPath("$.errores.correo")
                                .value("El correo es obligatorio"),
                        jsonPath("$.errores.contrasena")
                                .value("La contraseña es obligatoria"));
    }

    @Test
    void debeRechazarUnCorreoConFormatoInvalido()
            throws Exception {

        mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "correo-invalido",
                                  "contrasena": "Contrasena123"
                                }
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.title")
                                .value("Solicitud inválida"),
                        jsonPath("$.status").value(400),
                        jsonPath("$.errores.correo")
                                .value(
                                        "El correo debe tener un formato válido"));
    }

    @Test
    void debeRechazarUnCuerpoJsonInvalido()
            throws Exception {

        mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "usuario@nexodesk.com",
                                  "contrasena":
                                }
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.title")
                                .value("Solicitud inválida"),
                        jsonPath("$.status").value(400),
                        jsonPath("$.detail")
                                .value(
                                        "El cuerpo de la solicitud no es válido"));
    }

    @Test
    void debeMantenerPublicoElEndpointDeSalud()
            throws Exception {

        mockMvc.perform(
                get("/actuator/health")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.status").value("UP"));
    }

    @Test
    void debeProtegerLasDemasRutas()
            throws Exception {

        mockMvc.perform(
                get("/actuator/info")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.status").value(401));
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
}
