package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso: consultar planes de Internet del catalogo.
 */
public interface ConsultarPlanInternetUseCase {

    PlanInternet obtenerPorId(UUID planId);

    List<PlanInternet> listarActivos();

    List<PlanInternet> listarTodos();
}
