package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarAsignacionUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;

import java.util.List;
import java.util.UUID;

public class ConsultarAsignacionService implements ConsultarAsignacionUseCase {

    private final PlanAsignadoRepository repository;

    public ConsultarAsignacionService(PlanAsignadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanAsignado obtenerPorId(UUID asignacionId) {
        return repository.buscarPorId(asignacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe asignacion de plan con id " + asignacionId));
    }

    @Override
    public List<PlanAsignado> listarPorCliente(UUID clienteId) {
        return repository.listarPorCliente(clienteId);
    }

    @Override
    public List<PlanAsignado> listarActivasPorCliente(UUID clienteId) {
        return repository.listarActivasPorCliente(clienteId);
    }

    @Override
    public List<PlanAsignado> listarPorTipoServicio(TipoServicio tipoServicio) {
        return repository.listarPorTipoServicio(tipoServicio);
    }
}
