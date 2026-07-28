package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jayway.jsonpath.JsonPath;
import com.ricardoprieto.nexodesk.TestcontainersConfiguration;
import com.ricardoprieto.nexodesk.autenticacion.dominio.SesionAcceso;
import com.ricardoprieto.nexodesk.autenticacion.infraestructura.persistencia.SesionAccesoRepository;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioComando;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioResultado;
import com.ricardoprieto.nexodesk.usuarios.aplicacion.CrearUsuarioService;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;

@SpringBootTest
@AutoConfigureMockMvc
@Import({
        TestcontainersConfiguration.class,
        JwtAutenticacionIntegrationTest.ControladorProtegidoPrueba.class
})
@Transactional
class JwtAutenticacionIntegrationTest {

    private static final String ENDPOINT_INICIAR_SESION = "/api/v1/autenticacion/iniciar-sesion";

    private static final String ENDPOINT_CERRAR_SESION = "/api/v1/autenticacion/cerrar-sesion";

    private static final String ENDPOINT_PROTEGIDO = "/api/v1/pruebas/autenticacion";

    private static final String CREDENCIALES_INVALIDAS = "Las credenciales proporcionadas no son válidas";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CrearUsuarioService crearUsuarioService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JwtPropiedades jwtPropiedades;

    @Autowired
    private SesionAccesoRepository sesionAccesoRepository;

    @Test
    void debeEmitirUnJwtConLosClaimsEsperados()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Administrador",
                "administrador.jwt@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.ADMINISTRADOR);

        MvcResult resultado = mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "administrador.jwt@nexodesk.com",
                                  "contrasena": "ContrasenaSegura123"
                                }
                                """))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON),

                        jsonPath("$.token").isString(),
                        jsonPath("$.token").isNotEmpty(),
                        jsonPath("$.tipoToken").value("Bearer"),
                        jsonPath("$.expiraEn").isString(),

                        jsonPath("$.usuarioId")
                                .value(usuario.id().toString()),
                        jsonPath("$.correo")
                                .value(usuario.correo()),
                        jsonPath("$.rol")
                                .value("ADMINISTRADOR"),

                        jsonPath("$.contrasena").doesNotExist(),
                        jsonPath("$.contrasenaHash").doesNotExist())
                .andReturn();

        String token = extraerToken(resultado);

        Jwt jwt = jwtDecoder.decode(token);

        assertThat(jwt.getHeaders())
                .containsEntry("alg", "HS256");

        assertThat(jwt.getClaimAsString("iss"))
                .isEqualTo(jwtPropiedades.emisor());

        assertThat(jwt.getSubject())
                .isEqualTo(usuario.id().toString());

        assertThat(jwt.getId())
                .isNotBlank();

        assertThat(jwt.getIssuedAt())
                .isNotNull();

        assertThat(jwt.getExpiresAt())
                .isNotNull();

        assertThat(jwt.getExpiresAt())
                .isEqualTo(
                        jwt.getIssuedAt()
                                .plus(jwtPropiedades.duracion()));

        assertThat(jwt.getClaimAsString("usuarioId"))
                .isEqualTo(usuario.id().toString());

        assertThat(jwt.getClaimAsString("correo"))
                .isEqualTo(usuario.correo());

        assertThat(jwt.getClaimAsString("rol"))
                .isEqualTo("ADMINISTRADOR");
    }

    @Test
    void debeGenerarUnJtiDiferenteEnCadaInicioDeSesion()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Agente",
                "agente.jwt@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        String primerToken = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        String segundoToken = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        Jwt primerJwt = jwtDecoder.decode(primerToken);
        Jwt segundoJwt = jwtDecoder.decode(segundoToken);

        assertThat(primerToken)
                .isNotEqualTo(segundoToken);

        assertThat(primerJwt.getId())
                .isNotBlank()
                .isNotEqualTo(segundoJwt.getId());
    }

    @Test
    void debePermitirAccesoConUnBearerValido()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Administrador protegido",
                "protegido@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.ADMINISTRADOR);

        String token = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        MvcResult resultado = mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON),

                        jsonPath("$.nombre")
                                .value(usuario.id().toString()),

                        jsonPath("$.autoridades[?(@ == 'ROLE_ADMINISTRADOR')]")
                                .isNotEmpty())
                .andReturn();

        assertThat(resultado.getRequest().getSession(false))
                .isNull();

        assertThat(
                resultado.getResponse()
                        .getHeader(HttpHeaders.SET_COOKIE))
                .isNull();
    }

    @Test
    void debeRechazarUnTokenAlterado()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario token alterado",
                "alterado@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.SOLICITANTE);

        String tokenValido = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        String tokenAlterado = alterarFirma(tokenValido);

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + tokenAlterado)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),

                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer"),

                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),

                        jsonPath("$.title")
                                .value("Credenciales inválidas"),

                        jsonPath("$.status")
                                .value(401),

                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarUnTokenExpirado()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario token expirado",
                "expirado@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        String tokenExpirado = crearTokenExpirado(usuario);

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + tokenExpirado)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),

                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer"),

                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),

                        jsonPath("$.title")
                                .value("Credenciales inválidas"),

                        jsonPath("$.status")
                                .value(401),

                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRegistrarLaSesionAlIniciarSesion()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario con sesión",
                "sesion@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        String token = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        Jwt jwt = jwtDecoder.decode(token);

        SesionAcceso sesion = sesionAccesoRepository
                .findByJti(UUID.fromString(jwt.getId()))
                .orElseThrow();

        assertThat(sesion.getJti())
                .isEqualTo(UUID.fromString(jwt.getId()));

        assertThat(sesion.getUsuario().getId())
                .isEqualTo(usuario.id());

        assertThat(sesion.getEmitidoEn())
                .isEqualTo(jwt.getIssuedAt());

        assertThat(sesion.getExpiraEn())
                .isEqualTo(jwt.getExpiresAt());

        assertThat(sesion.getRevocadoEn())
                .isNull();
    }

    @Test
    void debeRechazarUnTokenSinSesionRegistrada()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario sin sesión",
                "sin.sesion@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.SOLICITANTE);

        String token = crearTokenSinSesion(usuario);

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),

                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer"),

                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),

                        jsonPath("$.status").value(401),

                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarUnTokenConSesionRevocada()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario revocado",
                "revocado@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        String token = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        Jwt jwt = jwtDecoder.decode(token);

        SesionAcceso sesion = sesionAccesoRepository
                .findByJti(UUID.fromString(jwt.getId()))
                .orElseThrow();

        sesion.revocar(Instant.now());
        sesionAccesoRepository.saveAndFlush(sesion);

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),

                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer"),

                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON),

                        jsonPath("$.status").value(401),

                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarUnTokenConIdentidadDistinta()
            throws Exception {

        CrearUsuarioResultado propietario = crearUsuario(
                "Propietario de sesión",
                "propietario@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        CrearUsuarioResultado otroUsuario = crearUsuario(
                "Otro usuario",
                "otro.usuario@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.SOLICITANTE);

        String tokenOriginal = extraerToken(
                iniciarSesion(
                        propietario.correo(),
                        "ContrasenaSegura123"));

        Jwt jwtOriginal = jwtDecoder.decode(tokenOriginal);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtPropiedades.emisor())
                .subject(otroUsuario.id().toString())
                .issuedAt(jwtOriginal.getIssuedAt())
                .expiresAt(jwtOriginal.getExpiresAt())
                .id(jwtOriginal.getId())
                .claim(
                        "usuarioId",
                        otroUsuario.id().toString())
                .claim(
                        "correo",
                        otroUsuario.correo())
                .claim(
                        "rol",
                        otroUsuario.rol().name())
                .build();

        String tokenConIdentidadDistinta = jwtEncoder.encode(
                JwtEncoderParameters.from(claims))
                .getTokenValue();

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + tokenConIdentidadDistinta)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),

                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer"),

                        jsonPath("$.status").value(401),

                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeCerrarLaSesionYRechazarElMismoToken()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario que cierra sesión",
                "cerrar.sesion@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        String token = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        Jwt jwt = jwtDecoder.decode(token);
        UUID jti = UUID.fromString(jwt.getId());

        mockMvc.perform(
                post(ENDPOINT_CERRAR_SESION)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token))
                .andExpectAll(
                        status().isNoContent(),
                        content().string(""));

        SesionAcceso sesion = sesionAccesoRepository
                .findByJti(jti)
                .orElseThrow();

        assertThat(sesion.getRevocadoEn()).isNotNull();

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isUnauthorized(),
                        jsonPath("$.status").value(401),
                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRechazarElCierreDeSesionSinBearer()
            throws Exception {

        mockMvc.perform(
                post(ENDPOINT_CERRAR_SESION))
                .andExpectAll(
                        status().isUnauthorized(),
                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer"),
                        jsonPath("$.status").value(401),
                        jsonPath("$.detail")
                                .value(CREDENCIALES_INVALIDAS));
    }

    @Test
    void debeRevocarSoloLaSesionUtilizada()
            throws Exception {

        CrearUsuarioResultado usuario = crearUsuario(
                "Usuario con dos sesiones",
                "dos.sesiones@nexodesk.com",
                "ContrasenaSegura123",
                RolUsuario.AGENTE);

        String primerToken = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        String segundoToken = extraerToken(
                iniciarSesion(
                        usuario.correo(),
                        "ContrasenaSegura123"));

        Jwt primerJwt = jwtDecoder.decode(primerToken);
        Jwt segundoJwt = jwtDecoder.decode(segundoToken);

        mockMvc.perform(
                post(ENDPOINT_CERRAR_SESION)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + primerToken))
                .andExpect(status().isNoContent());

        SesionAcceso primeraSesion = sesionAccesoRepository
                .findByJti(UUID.fromString(primerJwt.getId()))
                .orElseThrow();

        SesionAcceso segundaSesion = sesionAccesoRepository
                .findByJti(UUID.fromString(segundoJwt.getId()))
                .orElseThrow();

        assertThat(primeraSesion.getRevocadoEn()).isNotNull();
        assertThat(segundaSesion.getRevocadoEn()).isNull();

        mockMvc.perform(
                get(ENDPOINT_PROTEGIDO)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + segundoToken)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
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

    private MvcResult iniciarSesion(
            String correo,
            String contrasena)
            throws Exception {

        String cuerpo = """
                {
                  "correo": "%s",
                  "contrasena": "%s"
                }
                """.formatted(correo, contrasena);

        return mockMvc.perform(
                post(ENDPOINT_INICIAR_SESION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.token").isNotEmpty(),
                        jsonPath("$.tipoToken").value("Bearer"))
                .andReturn();
    }

    private String extraerToken(
            MvcResult resultado)
            throws Exception {

        return JsonPath.read(
                resultado.getResponse()
                        .getContentAsString(),
                "$.token");
    }

    private String alterarFirma(
            String token) {

        String[] partes = token.split("\\.", -1);

        if (partes.length != 3
                || partes[2].isBlank()) {

            throw new IllegalArgumentException(
                    "El token JWT no tiene un formato válido");
        }

        char primerCaracter = partes[2].charAt(0);

        char reemplazo = primerCaracter == 'A'
                ? 'B'
                : 'A';

        String firmaAlterada = reemplazo + partes[2].substring(1);

        return partes[0]
                + "."
                + partes[1]
                + "."
                + firmaAlterada;
    }

    private String crearTokenExpirado(
            CrearUsuarioResultado usuario) {

        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtPropiedades.emisor())
                .subject(usuario.id().toString())
                .issuedAt(
                        ahora.minus(
                                Duration.ofMinutes(10)))
                .expiresAt(
                        ahora.minus(
                                Duration.ofMinutes(5)))
                .id(UUID.randomUUID().toString())
                .claim(
                        "usuarioId",
                        usuario.id().toString())
                .claim(
                        "correo",
                        usuario.correo())
                .claim(
                        "rol",
                        usuario.rol().name())
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    private String crearTokenSinSesion(
            CrearUsuarioResultado usuario) {

        Instant ahora = Instant.now()
                .truncatedTo(
                        java.time.temporal.ChronoUnit.SECONDS);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtPropiedades.emisor())
                .subject(usuario.id().toString())
                .issuedAt(ahora)
                .expiresAt(
                        ahora.plus(
                                jwtPropiedades.duracion()))
                .id(UUID.randomUUID().toString())
                .claim(
                        "usuarioId",
                        usuario.id().toString())
                .claim(
                        "correo",
                        usuario.correo())
                .claim(
                        "rol",
                        usuario.rol().name())
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    /**
     * Controlador disponible únicamente dentro de este contexto de pruebas.
     */
    @RestController
    static class ControladorProtegidoPrueba {

        @GetMapping(ENDPOINT_PROTEGIDO)
        Map<String, Object> consultar(
                Authentication authentication) {

            return Map.of(
                    "nombre",
                    authentication.getName(),

                    "autoridades",
                    authentication
                            .getAuthorities()
                            .stream()
                            .map(authority -> authority.getAuthority())
                            .toList());
        }
    }
}
