package com.ricardoprieto.nexodesk.usuarios.dominio;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Representa a una persona que puede utilizar NexoDesk.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 254)
    private String correo;

    @Column(name = "contrasena_hash", nullable = false, length = 255)
    private String contrasenaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RolUsuario rol;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    /**
     * Constructor requerido por JPA.
     */
    protected Usuario() {
    }

    /**
     * Crea un nuevo usuario activo.
     */
    public Usuario(
            String nombre,
            String correo,
            String contrasenaHash,
            RolUsuario rol) {

        this.nombre = validarTexto(nombre, "El nombre es obligatorio");
        this.correo = normalizarCorreo(correo);
        this.contrasenaHash = validarTexto(
                contrasenaHash,
                "El hash de la contraseña es obligatorio");
        this.rol = Objects.requireNonNull(
                rol,
                "El rol es obligatorio");
        this.activo = true;
    }

    /**
     * Asigna las fechas antes de insertar el usuario.
     */
    @PrePersist
    void antesDeCrear() {
        Instant ahora = Instant.now();

        this.creadoEn = ahora;
        this.actualizadoEn = ahora;
    }

    /**
     * Actualiza la fecha antes de modificar el usuario.
     */
    @PreUpdate
    void antesDeActualizar() {
        this.actualizadoEn = Instant.now();
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }

    private static String normalizarCorreo(String correo) {
        String correoValidado = validarTexto(
                correo,
                "El correo es obligatorio");

        return correoValidado
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private static String validarTexto(
            String valor,
            String mensaje) {

        Objects.requireNonNull(valor, mensaje);

        String valorLimpio = valor.trim();

        if (valorLimpio.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }

        return valorLimpio;
    }
}
