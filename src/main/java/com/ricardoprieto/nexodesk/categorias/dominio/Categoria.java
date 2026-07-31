package com.ricardoprieto.nexodesk.categorias.dominio;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Representa una categoría utilizada para clasificar tickets de soporte.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    /**
     * Constructor requerido por JPA.
     */
    protected Categoria() {
    }

    /**
     * Crea una categoría activa.
     */
    public Categoria(String nombre, String descripcion) {
        this.nombre = validarNombre(nombre);
        this.descripcion = normalizarDescripcion(descripcion);
        this.activo = true;
    }

    /**
     * Actualiza los datos editables de la categoría.
     */
    public void actualizar(String nombre, String descripcion) {
        this.nombre = validarNombre(nombre);
        this.descripcion = normalizarDescripcion(descripcion);
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    @PrePersist
    void antesDeCrear() {
        Instant ahora = Instant.now();

        this.creadoEn = ahora;
        this.actualizadoEn = ahora;
    }

    @PreUpdate
    void antesDeActualizar() {
        this.actualizadoEn = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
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

    private static String validarNombre(String nombre) {
        Objects.requireNonNull(
                nombre,
                "El nombre de la categoría es obligatorio");

        String nombreLimpio = nombre.trim();

        if (nombreLimpio.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la categoría es obligatorio");
        }

        if (nombreLimpio.length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre de la categoría no puede superar 100 caracteres");
        }

        return nombreLimpio;
    }

    private static String normalizarDescripcion(String descripcion) {
        if (descripcion == null) {
            return null;
        }

        String descripcionLimpia = descripcion.trim();

        if (descripcionLimpia.isBlank()) {
            return null;
        }

        if (descripcionLimpia.length() > 500) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar 500 caracteres");
        }

        return descripcionLimpia;
    }
}
