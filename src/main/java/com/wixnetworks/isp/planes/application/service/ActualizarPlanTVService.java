package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

import java.util.UUID;

public class ActualizarPlanTVService implements ActualizarPlanTVUseCase {

    private final PlanTVRepository repository;

    public ActualizarPlanTVService(PlanTVRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanTV cambiarDatos(CambiarDatosPlanTVCommand comando) {
        PlanTV plan = obtenerPlan(comando.planId());

        if (comando.nombre() != null && !comando.nombre().isBlank()) {
            plan.cambiarNombre(comando.nombre());
        }
        if (comando.descripcion() != null) {
            plan.cambiarDescripcion(comando.descripcion());
        }
        if (comando.precioMensual() != null) {
            plan.cambiarPrecio(Dinero.de(comando.precioMensual()));
        }
        if (comando.cantidadCanales() != null) {
            plan.cambiarCantidadCanales(comando.cantidadCanales());
        }
        if (comando.incluyeHD() != null) {
            plan.cambiarIncluyeHD(comando.incluyeHD());
        }
        if (comando.proveedor() != null && !comando.proveedor().isBlank()) {
            plan.cambiarProveedor(comando.proveedor());
        }
        if (comando.dispositivosSimultaneos() != null) {
            plan.cambiarDispositivosSimultaneos(comando.dispositivosSimultaneos());
        }

        return repository.guardar(plan);
    }

    @Override
    public PlanTV descontinuar(UUID planId) {
        PlanTV plan = obtenerPlan(planId);
        plan.descontinuar();
        return repository.guardar(plan);
    }

    @Override
    public PlanTV reactivar(UUID planId) {
        PlanTV plan = obtenerPlan(planId);
        plan.reactivar();
        return repository.guardar(plan);
    }

    private PlanTV obtenerPlan(UUID id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe plan de TV con id " + id));
    }
}
