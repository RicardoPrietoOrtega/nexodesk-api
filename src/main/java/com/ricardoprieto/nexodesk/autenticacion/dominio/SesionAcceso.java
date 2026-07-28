package com.ricardoprieto.nexodesk.autenticacion.dominio;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Representa una sesión creada mediante un token JWT.
 */
@Entity
@Table(name = "sesiones_acceso")
public class SesionAcceso {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID jti;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(name = "emitido_en", nullable = false, updatable = false)
    private Instant emitidoEn;

    @Column(name = "expira_en", nullable = false, updatable = false)
    private Instant expiraEn;

    @Column(name = "revocado_en")
    private Instant revocadoEn;

    /**
     * Constructor requerido por JPA.
     */
    protected SesionAcceso() {
    }

    /**
     * Registra una nueva sesión activa.
     */
    public SesionAcceso(
            UUID jti,
            Usuario usuario,
            Instant emitidoEn,
            Instant expiraEn) {

        this.jti = Objects.requireNonNull(
                jti,
                "El jti es obligatorio");

        this.usuario = Objects.requireNonNull(
                usuario,
                "El usuario es obligatorio");

        this.emitidoEn = Objects.requireNonNull(
                emitidoEn,
                "La fecha de emisión es obligatoria");

        this.expiraEn = Objects.requireNonNull(
                expiraEn,
                "La fecha de expiración es obligatoria");

        if (!expiraEn.isAfter(emitidoEn)) {
            throw new IllegalArgumentException(
                    "La expiración debe ser posterior a la emisión");
        }
    }

    /**
     * Marca la sesión como revocada.
     */
    public void revocar(Instant revocadoEn) {
        Instant fechaRevocacion = Objects.requireNonNull(
                revocadoEn,
                "La fecha de revocación es obligatoria");

        if (fechaRevocacion.isBefore(emitidoEn)) {
            throw new IllegalArgumentException(
                    "La revocación no puede ser anterior a la emisión");
        }

        this.revocadoEn = fechaRevocacion;
    }

    public boolean estaRevocada() {
        return revocadoEn != null;
    }

    public boolean estaExpirada(Instant ahora) {
        Objects.requireNonNull(
                ahora,
                "La fecha actual es obligatoria");

        return !ahora.isBefore(expiraEn);
    }

    public UUID getJti() {
        return jti;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getEmitidoEn() {
        return emitidoEn;
    }

    public Instant getExpiraEn() {
        return expiraEn;
    }

    public Instant getRevocadoEn() {
        return revocadoEn;
    }
}
