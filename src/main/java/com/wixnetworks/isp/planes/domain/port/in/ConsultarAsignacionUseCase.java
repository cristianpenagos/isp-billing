package com.wixnetworks.isp.planes.domain.port.in;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso: consultar asignaciones de planes.
 */
public interface ConsultarAsignacionUseCase {

    PlanAsignado obtenerPorId(UUID asignacionId);

    List<PlanAsignado> listarPorCliente(UUID clienteId);

    List<PlanAsignado> listarActivasPorCliente(UUID clienteId);

    List<PlanAsignado> listarPorTipoServicio(TipoServicio tipoServicio);
}
