package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

import java.util.UUID;

public class ActualizarPlanInternetService implements ActualizarPlanInternetUseCase {

    private final PlanInternetRepository repository;

    public ActualizarPlanInternetService(PlanInternetRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanInternet cambiarDatos(CambiarDatosPlanInternetCommand comando) {
        PlanInternet plan = obtenerPlan(comando.planId());

        if (comando.nombre() != null && !comando.nombre().isBlank()) {
            plan.cambiarNombre(comando.nombre());
        }
        if (comando.descripcion() != null) {
            plan.cambiarDescripcion(comando.descripcion());
        }
        if (comando.precioMensual() != null) {
            plan.cambiarPrecio(Dinero.de(comando.precioMensual()));
        }
        if (comando.velocidadBajadaMbps() != null && comando.velocidadSubidaMbps() != null) {
            plan.cambiarVelocidad(VelocidadInternet.de(
                    comando.velocidadBajadaMbps(),
                    comando.velocidadSubidaMbps()
            ));
        }

        return repository.guardar(plan);
    }

    @Override
    public PlanInternet descontinuar(UUID planId) {
        PlanInternet plan = obtenerPlan(planId);
        plan.descontinuar();
        return repository.guardar(plan);
    }

    @Override
    public PlanInternet reactivar(UUID planId) {
        PlanInternet plan = obtenerPlan(planId);
        plan.reactivar();
        return repository.guardar(plan);
    }

    private PlanInternet obtenerPlan(UUID id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe plan de Internet con id " + id));
    }
}
