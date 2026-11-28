package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;

import java.math.BigDecimal;

/**
 * Caso de uso: registrar un plan de Internet nuevo en el catalogo.
 */
public interface RegistrarPlanInternetUseCase {

    PlanInternet ejecutar(RegistrarPlanInternetCommand comando);

    record RegistrarPlanInternetCommand(
            String nombre,
            String descripcion,
            BigDecimal precioMensual,
            int velocidadBajadaMbps,
            int velocidadSubidaMbps
    ) {}
}
