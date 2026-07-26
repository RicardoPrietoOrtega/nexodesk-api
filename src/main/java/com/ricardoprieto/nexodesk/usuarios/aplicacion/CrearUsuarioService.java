package com.ricardoprieto.nexodesk.usuarios.aplicacion;

import java.util.Locale;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;
import com.ricardoprieto.nexodesk.usuarios.infraestructura.persistencia.UsuarioRepository;

/**
 * Caso de uso encargado de crear usuarios internos.
 */
@Service
public class CrearUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CrearUsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un usuario y almacena únicamente su contraseña codificada.
     */
    @Transactional
    public CrearUsuarioResultado crear(CrearUsuarioComando comando) {
        Objects.requireNonNull(
                comando,
                "El comando para crear el usuario es obligatorio");

        String correoNormalizado = normalizarCorreo(comando.correo());
        String contrasena = validarContrasena(comando.contrasena());

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new CorreoYaRegistradoException(correoNormalizado);
        }

        String contrasenaHash = passwordEncoder.encode(contrasena);

        Usuario usuario = new Usuario(
                comando.nombre(),
                correoNormalizado,
                contrasenaHash,
                comando.rol());

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return CrearUsuarioResultado.desde(usuarioGuardado);
    }

    private static String normalizarCorreo(String correo) {
        Objects.requireNonNull(
                correo,
                "El correo es obligatorio");

        String correoNormalizado = correo
                .trim()
                .toLowerCase(Locale.ROOT);

        if (correoNormalizado.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo es obligatorio");
        }

        return correoNormalizado;
    }

    private static String validarContrasena(String contrasena) {
        Objects.requireNonNull(
                contrasena,
                "La contraseña es obligatoria");

        if (contrasena.isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria");
        }

        return contrasena;
    }
}
