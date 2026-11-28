package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;

import java.util.UUID;

/**
 * Caso de uso: actualizar una asignacion existente.
 *
 * Por ahora solo soporta cancelar. CANCELADA es terminal (no reactivable):
 * una nueva contratacion requiere crear una nueva asignacion para preservar
 * el historial. El interface deja espacio para crecer en el futuro.
 */
public interface ActualizarAsignacionUseCase {

    PlanAsignado cancelar(UUID asignacionId);
}
