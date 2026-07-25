package com.ricardoprieto.nexodesk.usuarios.dominio;

/**
 * Roles disponibles para los usuarios de NexoDesk.
 */
public enum RolUsuario {

    /**
     * Empleado que registra y consulta sus solicitudes de soporte.
     */
    SOLICITANTE,

    /**
     * Integrante del equipo de soporte que atiende tickets.
     */
    AGENTE,

    /**
     * Responsable de administrar usuarios y configuración del sistema.
     */
    ADMINISTRADOR
}
