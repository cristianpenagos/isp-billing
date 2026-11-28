package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanTV;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso: consultar planes de TV del catalogo.
 */
public interface ConsultarPlanTVUseCase {

    PlanTV obtenerPorId(UUID planId);

    List<PlanTV> listarActivos();

    List<PlanTV> listarTodos();
}
