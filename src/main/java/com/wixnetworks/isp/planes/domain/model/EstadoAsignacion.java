package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;

/**
 * Estados posibles de la asignacion de un plan a un cliente.
 *
 * Reglas:
 *  - ACTIVA: el servicio esta vigente, debe facturarse mensualmente
 *  - CANCELADA: el servicio fue dado de baja, es estado TERMINAL
 *
 * Una vez CANCELADA no vuelve a ACTIVA. Si el cliente quiere el
 * servicio de nuevo, se crea una nueva asignacion (preserva historial).
 */
public enum EstadoAsignacion {
    ACTIVA,
    CANCELADA;

    public void validarTransicionA(EstadoAsignacion nuevoEstado) {
        if (this == CANCELADA) {
            throw new ConflictoEstadoException(
                    "No se puede cambiar el estado de una asignacion CANCELADA");
        }
        if (this == nuevoEstado) {
            throw new ConflictoEstadoException(
                    "La asignacion ya esta en estado " + nuevoEstado);
        }
    }

    public boolean estaActiva() {
        return this == ACTIVA;
    }

    public boolean estaCancelada() {
        return this == CANCELADA;
    }
}