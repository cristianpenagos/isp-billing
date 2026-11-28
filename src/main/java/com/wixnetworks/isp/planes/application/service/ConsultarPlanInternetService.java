package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;

import java.util.List;
import java.util.UUID;

public class ConsultarPlanInternetService implements ConsultarPlanInternetUseCase {

    private final PlanInternetRepository repository;

    public ConsultarPlanInternetService(PlanInternetRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanInternet obtenerPorId(UUID planId) {
        return repository.buscarPorId(planId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe plan de Internet con id " + planId));
    }

    @Override
    public List<PlanInternet> listarActivos() {
        return repository.listarPorEstado(EstadoPlan.ACTIVO);
    }

    @Override
    public List<PlanInternet> listarTodos() {
        return repository.listarTodos();
    }
}
