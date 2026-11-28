package com.wixnetworks.isp.planes.infrastructure.web.mapper;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.infrastructure.web.dto.PlanAsignadoResponse;
import com.wixnetworks.isp.planes.infrastructure.web.dto.PlanInternetResponse;
import com.wixnetworks.isp.planes.infrastructure.web.dto.PlanTVResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper web para los 3 aggregates del modulo Planes.
 * Convierte aggregates del dominio a Responses del API.
 */
@Component
public class PlanesWebMapper {

    public PlanInternetResponse aResponse(PlanInternet plan) {
        return new PlanInternetResponse(
                plan.id(),
                plan.nombre(),
                plan.descripcion().orElse(null),
                plan.precioMensual().valor(),
                plan.precioMensual().formato(),
                plan.velocidad().bajadaMbps(),
                plan.velocidad().subidaMbps(),
                plan.velocidad().formato(),
                plan.estado(),
                plan.fechaCreacion()
        );
    }

    public PlanTVResponse aResponse(PlanTV plan) {
        return new PlanTVResponse(
                plan.id(),
                plan.nombre(),
                plan.descripcion().orElse(null),
                plan.precioMensual().valor(),
                plan.precioMensual().formato(),
                plan.cantidadCanales(),
                plan.incluyeHD(),
                plan.proveedor(),
                plan.dispositivosSimultaneos(),
                plan.estado(),
                plan.fechaCreacion()
        );
    }

    public PlanAsignadoResponse aResponse(PlanAsignado asignacion) {
        return new PlanAsignadoResponse(
                asignacion.id(),
                asignacion.clienteId(),
                asignacion.tipoServicio(),
                asignacion.planId(),
                asignacion.precioCongelado().valor(),
                asignacion.precioCongelado().formato(),
                asignacion.fechaInicio(),
                asignacion.estado(),
                asignacion.fechaCancelacion().orElse(null),
                asignacion.fechaRegistro()
        );
    }
}
