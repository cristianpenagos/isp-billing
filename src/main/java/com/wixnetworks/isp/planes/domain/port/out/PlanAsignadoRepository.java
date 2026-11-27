package com.wixnetworks.isp.planes.domain.port.out;

import com.wixnetworks.isp.planes.domain.model.EstadoAsignacion;
import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida para persistencia de PlanAsignado.
 *
 * Las asignaciones tampoco se borran: se CANCELAN (estado terminal).
 * Esto preserva el historial completo de servicios por cliente.
 */
public interface PlanAsignadoRepository {

    PlanAsignado guardar(PlanAsignado asignacion);

    Optional<PlanAsignado> buscarPorId(UUID id);

    /**
     * Lista TODAS las asignaciones de un cliente (activas y canceladas).
     * Util para historial.
     */
    List<PlanAsignado> listarPorCliente(UUID clienteId);

    /**
     * Lista las asignaciones ACTIVAS de un cliente.
     * Util para generar facturas del mes.
     */
    List<PlanAsignado> listarActivasPorCliente(UUID clienteId);

    /**
     * Lista asignaciones por tipo de servicio.
     * Util para reportes ("cuantos clientes tienen TV").
     */
    List<PlanAsignado> listarPorTipoServicio(TipoServicio tipo);

    /**
     * Lista asignaciones filtradas por estado.
     */
    List<PlanAsignado> listarPorEstado(EstadoAsignacion estado);

    /**
     * Cuenta asignaciones activas vinculadas a un plan del catalogo.
     * Util para saber si se puede eliminar un plan (aunque no eliminamos,
     * puede usarse para alertas "este plan tiene N clientes activos").
     */
    long contarAsignacionesActivasPorPlan(UUID planId);
}