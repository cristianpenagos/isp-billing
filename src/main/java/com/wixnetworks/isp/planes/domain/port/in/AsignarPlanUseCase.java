package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Caso de uso: asignar un plan (Internet o TV) a un cliente.
 *
 * El service es responsable de:
 *  - Verificar que el cliente existe
 *  - Verificar que el plan existe y esta ACTIVO
 *  - Tomar el precio actual del plan como precioCongelado
 *  - Bloquear si el cliente ya tiene una asignacion ACTIVA del mismo tipoServicio
 */
public interface AsignarPlanUseCase {

    PlanAsignado ejecutar(AsignarPlanCommand comando);

    record AsignarPlanCommand(
            UUID clienteId,
            TipoServicio tipoServicio,
            UUID planId,
            LocalDate fechaInicio
    ) {}
}
