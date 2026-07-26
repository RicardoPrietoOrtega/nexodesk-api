package com.ricardoprieto.nexodesk.autenticacion.infraestructura.seguridad;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ricardoprieto.nexodesk.usuarios.dominio.RolUsuario;
import com.ricardoprieto.nexodesk.usuarios.dominio.Usuario;

/**
 * Representa a un usuario de NexoDesk dentro de Spring Security.
 */
public final class UsuarioPrincipal implements UserDetails {

    private final UUID id;
    private final String correo;
    private final String contrasenaHash;
    private final RolUsuario rol;
    private final boolean activo;
    private final List<GrantedAuthority> authorities;

    public UsuarioPrincipal(Usuario usuario) {
        this.id = usuario.getId();
        this.correo = usuario.getCorreo();
        this.contrasenaHash = usuario.getContrasenaHash();
        this.rol = usuario.getRol();
        this.activo = usuario.isActivo();

        this.authorities = List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getRol().name()));
    }

    public UUID getId() {
        return id;
    }

    public RolUsuario getRol() {
        return rol;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return contrasenaHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
