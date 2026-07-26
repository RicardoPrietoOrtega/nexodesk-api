package com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ricardoprieto.nexodesk.TestcontainersConfiguration;
import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void debeGuardarYRecuperarUnUsuarioPorCorreo() {
        Usuario usuario = new Usuario(
                "Ricardo Prieto",
                "RICARDO@EJEMPLO.COM",
                "hash-de-prueba",
                RolUsuario.SOLICITANTE);

        Usuario usuarioGuardado = usuarioRepository.saveAndFlush(usuario);

        var resultado = usuarioRepository.findByCorreo("ricardo@ejemplo.com");

        assertThat(usuarioGuardado.getId()).isNotNull();
        assertThat(usuarioGuardado.getCorreo())
                .isEqualTo("ricardo@ejemplo.com");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNombre())
                .isEqualTo("Ricardo Prieto");
        assertThat(resultado.get().getRol())
                .isEqualTo(RolUsuario.SOLICITANTE);
        assertThat(resultado.get().isActivo()).isTrue();
        assertThat(resultado.get().getCreadoEn()).isNotNull();
        assertThat(resultado.get().getActualizadoEn()).isNotNull();
    }

    @Test
    void noDebePermitirCorreosDuplicados() {
        Usuario primerUsuario = new Usuario(
                "Primer usuario",
                "usuario@nexodesk.com",
                "primer-hash",
                RolUsuario.SOLICITANTE);

        usuarioRepository.saveAndFlush(primerUsuario);

        Usuario segundoUsuario = new Usuario(
                "Segundo usuario",
                "USUARIO@NEXODESK.COM",
                "segundo-hash",
                RolUsuario.AGENTE);

        assertThatThrownBy(
                () -> usuarioRepository.saveAndFlush(segundoUsuario))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
