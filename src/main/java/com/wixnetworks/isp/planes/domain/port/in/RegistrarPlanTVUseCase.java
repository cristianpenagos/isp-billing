package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanTV;

import java.math.BigDecimal;

/**
 * Caso de uso: registrar un plan de TV nuevo en el catalogo.
 */
public interface RegistrarPlanTVUseCase {

    PlanTV ejecutar(RegistrarPlanTVCommand comando);

    record RegistrarPlanTVCommand(
            String nombre,
            String descripcion,
            BigDecimal precioMensual,
            int cantidadCanales,
            boolean incluyeHD,
            String proveedor,
            int dispositivosSimultaneos
    ) {}
}
