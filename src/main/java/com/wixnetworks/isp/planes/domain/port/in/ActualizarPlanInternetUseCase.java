package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Caso de uso: actualizar un plan de Internet existente (datos y estado).
 */
public interface ActualizarPlanInternetUseCase {

    PlanInternet cambiarDatos(CambiarDatosPlanInternetCommand comando);

    PlanInternet descontinuar(UUID planId);

    PlanInternet reactivar(UUID planId);

    /**
     * Cada campo es opcional: null significa "no cambiar".
     * velocidadBajadaMbps y velocidadSubidaMbps viajan juntas (o ambas o ninguna).
     */
    record CambiarDatosPlanInternetCommand(
            UUID planId,
            String nombre,
            String descripcion,
            BigDecimal precioMensual,
            Integer velocidadBajadaMbps,
            Integer velocidadSubidaMbps
    ) {}
}
