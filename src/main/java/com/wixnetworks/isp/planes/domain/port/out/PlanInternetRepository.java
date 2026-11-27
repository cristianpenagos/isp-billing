package com.wixnetworks.isp.planes.domain.port.out;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida para persistencia de PlanInternet.
 *
 * NOTA: NO existe metodo delete(). Los planes nunca se borran,
 * solo se DESCONTINUAN (preserva historial).
 */
public interface PlanInternetRepository {

    PlanInternet guardar(PlanInternet plan);

    Optional<PlanInternet> buscarPorId(UUID id);

    List<PlanInternet> listarTodos();

    List<PlanInternet> listarPorEstado(EstadoPlan estado);

    boolean existeConId(UUID id);
}