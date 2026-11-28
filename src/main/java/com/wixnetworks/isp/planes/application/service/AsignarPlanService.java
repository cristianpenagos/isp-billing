package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.clientes.domain.port.out.ClienteRepository;
import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

import java.util.List;
import java.util.UUID;

/**
 * Implementacion de AsignarPlanUseCase.
 *
 * Es el service mas complejo de la capa de aplicacion porque orquesta
 * varios aggregates (Cliente + PlanInternet/TV + PlanAsignado).
 *
 * Reglas aplicadas:
 *  1. El cliente debe existir (RecursoNoEncontradoException si no)
 *  2. El plan debe existir y poder contratarse (estado ACTIVO)
 *  3. El cliente no debe tener otra asignacion ACTIVA del mismo tipoServicio
 *     (DEUDA: no soporta multiples viviendas por cliente, decision diferida)
 *  4. El precioCongelado se toma del precio actual del plan al momento de asignar
 */
public class AsignarPlanService implements AsignarPlanUseCase {

    private final PlanAsignadoRepository asignadoRepository;
    private final PlanInternetRepository planInternetRepository;
    private final PlanTVRepository planTVRepository;
    private final ClienteRepository clienteRepository;

    public AsignarPlanService(PlanAsignadoRepository asignadoRepository,
                              PlanInternetRepository planInternetRepository,
                              PlanTVRepository planTVRepository,
                              ClienteRepository clienteRepository) {
        this.asignadoRepository = asignadoRepository;
        this.planInternetRepository = planInternetRepository;
        this.planTVRepository = planTVRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public PlanAsignado ejecutar(AsignarPlanCommand comando) {
        verificarClienteExiste(comando.clienteId());

        Dinero precioCongelado = obtenerPrecioDePlanContratable(
                comando.tipoServicio(), comando.planId());

        verificarNoHayDuplicadoDelMismoTipo(comando.clienteId(), comando.tipoServicio());

        PlanAsignado nueva = PlanAsignado.crear(
                comando.clienteId(),
                comando.tipoServicio(),
                comando.planId(),
                precioCongelado,
                comando.fechaInicio()
        );

        return asignadoRepository.guardar(nueva);
    }

    private void verificarClienteExiste(UUID clienteId) {
        if (clienteRepository.buscarPorId(clienteId).isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "No existe cliente con id " + clienteId);
        }
    }

    private Dinero obtenerPrecioDePlanContratable(TipoServicio tipo, UUID planId) {
        return switch (tipo) {
            case INTERNET -> {
                PlanInternet plan = planInternetRepository.buscarPorId(planId)
                        .orElseThrow(() -> new RecursoNoEncontradoException(
                                "No existe plan de Internet con id " + planId));
                if (!plan.puedeSerContratado()) {
                    throw new ConflictoEstadoException(
                            "El plan '" + plan.nombre() + "' esta " + plan.estado() +
                                    " y no puede asignarse");
                }
                yield plan.precioMensual();
            }
            case TV -> {
                PlanTV plan = planTVRepository.buscarPorId(planId)
                        .orElseThrow(() -> new RecursoNoEncontradoException(
                                "No existe plan de TV con id " + planId));
                if (!plan.puedeSerContratado()) {
                    throw new ConflictoEstadoException(
                            "El plan '" + plan.nombre() + "' esta " + plan.estado() +
                                    " y no puede asignarse");
                }
                yield plan.precioMensual();
            }
        };
    }

    private void verificarNoHayDuplicadoDelMismoTipo(UUID clienteId, TipoServicio tipo) {
        List<PlanAsignado> activas = asignadoRepository.listarActivasPorCliente(clienteId);
        boolean yaTieneDelTipo = activas.stream()
                .anyMatch(a -> a.tipoServicio() == tipo);
        if (yaTieneDelTipo) {
            throw new ConflictoEstadoException(
                    "El cliente ya tiene un plan " + tipo +
                            " activo. Cancele el actual antes de asignar otro.");
        }
    }
}
