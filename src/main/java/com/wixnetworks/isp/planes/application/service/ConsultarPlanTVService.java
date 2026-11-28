package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;

import java.util.List;
import java.util.UUID;

public class ConsultarPlanTVService implements ConsultarPlanTVUseCase {

    private final PlanTVRepository repository;

    public ConsultarPlanTVService(PlanTVRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanTV obtenerPorId(UUID planId) {
        return repository.buscarPorId(planId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe plan de TV con id " + planId));
    }

    @Override
    public List<PlanTV> listarActivos() {
        return repository.listarPorEstado(EstadoPlan.ACTIVO);
    }

    @Override
    public List<PlanTV> listarTodos() {
        return repository.listarTodos();
    }
}
