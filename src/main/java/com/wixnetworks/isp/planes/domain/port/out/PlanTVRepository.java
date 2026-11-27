package com.wixnetworks.isp.planes.domain.port.out;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida para persistencia de PlanTV.
 *
 * NOTA: NO existe metodo delete(). Los planes nunca se borran,
 * solo se DESCONTINUAN (preserva historial).
 */
public interface PlanTVRepository {

    PlanTV guardar(PlanTV plan);

    Optional<PlanTV> buscarPorId(UUID id);

    List<PlanTV> listarTodos();

    List<PlanTV> listarPorEstado(EstadoPlan estado);

    boolean existeConId(UUID id);
}