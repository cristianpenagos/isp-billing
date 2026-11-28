package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanTV;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Caso de uso: actualizar un plan de TV existente (datos y estado).
 */
public interface ActualizarPlanTVUseCase {

    PlanTV cambiarDatos(CambiarDatosPlanTVCommand comando);

    PlanTV descontinuar(UUID planId);

    PlanTV reactivar(UUID planId);

    /**
     * Cada campo es opcional: null significa "no cambiar".
     * incluyeHD es Boolean (no boolean) para poder distinguir "no cambiar" de "setear false".
     */
    record CambiarDatosPlanTVCommand(
            UUID planId,
            String nombre,
            String descripcion,
            BigDecimal precioMensual,
            Integer cantidadCanales,
            Boolean incluyeHD,
            String proveedor,
            Integer dispositivosSimultaneos
    ) {}
}
