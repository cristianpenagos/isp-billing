package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarAsignacionUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;

import java.util.UUID;

public class ActualizarAsignacionService implements ActualizarAsignacionUseCase {

    private final PlanAsignadoRepository repository;

    public ActualizarAsignacionService(PlanAsignadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanAsignado cancelar(UUID asignacionId) {
        PlanAsignado asignacion = obtenerAsignacion(asignacionId);
        asignacion.cancelar();
        return repository.guardar(asignacion);
    }

    private PlanAsignado obtenerAsignacion(UUID id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe asignacion de plan con id " + id));
    }
}
