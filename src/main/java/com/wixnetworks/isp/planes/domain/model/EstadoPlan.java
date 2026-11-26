package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;

/**
 * Estados posibles de un plan en el catalogo.
 *
 * Reglas del negocio:
 *  - ACTIVO: plan disponible para contratar
 *  - DESCONTINUADO: plan historico, nadie nuevo puede contratarlo
 *                    pero clientes que ya lo tienen conservan su precio
 *                    (ver precioCongelado en PlanAsignado)
 *
 * Transiciones permitidas:
 *  - ACTIVO -> DESCONTINUADO (plan sacado de venta)
 *  - DESCONTINUADO -> ACTIVO (reactivar un plan que se habia sacado)
 */
public enum EstadoPlan {
    ACTIVO,
    DESCONTINUADO;

    /**
     * Valida que la transicion al nuevo estado sea permitida.
     * Si es invalida (ej: ACTIVO -> ACTIVO), lanza excepcion.
     */
    public void validarTransicionA(EstadoPlan nuevoEstado) {
        if (this == nuevoEstado) {
            throw new ConflictoEstadoException(
                    "El plan ya esta en estado " + nuevoEstado);
        }
    }

    public boolean esActivo() {
        return this == ACTIVO;
    }

    public boolean estaDescontinuado() {
        return this == DESCONTINUADO;
    }

    /**
     * Un plan DESCONTINUADO no puede ser contratado por clientes nuevos,
     * pero ACTIVO si puede asignarse.
     */
    public boolean puedeSerContratado() {
        return this == ACTIVO;
    }
}