package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoAsignacion;
import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PlanAsignadoRepositoryAdapter implements PlanAsignadoRepository {

    private final PlanAsignadoJpaRepository jpaRepository;
    private final PlanAsignadoJpaMapper mapper;

    public PlanAsignadoRepositoryAdapter(PlanAsignadoJpaRepository jpaRepository,
                                           PlanAsignadoJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public PlanAsignado guardar(PlanAsignado asignacion) {
        PlanAsignadoJpaEntity entity = mapper.aEntity(asignacion);
        return mapper.aDominio(jpaRepository.save(entity));
    }

    @Override
    public Optional<PlanAsignado> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(mapper::aDominio);
    }

    @Override
    public List<PlanAsignado> listarPorCliente(UUID clienteId) {
        return jpaRepository.findByClienteId(clienteId).stream()
            .map(mapper::aDominio).toList();
    }

    @Override
    public List<PlanAsignado> listarActivasPorCliente(UUID clienteId) {
        return jpaRepository.findByClienteIdAndEstado(clienteId, EstadoAsignacion.ACTIVA)
            .stream().map(mapper::aDominio).toList();
    }

    @Override
    public List<PlanAsignado> listarPorTipoServicio(TipoServicio tipo) {
        return jpaRepository.findByTipoServicio(tipo).stream()
            .map(mapper::aDominio).toList();
    }

    @Override
    public List<PlanAsignado> listarPorEstado(EstadoAsignacion estado) {
        return jpaRepository.findByEstado(estado).stream()
            .map(mapper::aDominio).toList();
    }

    @Override
    public long contarAsignacionesActivasPorPlan(UUID planId) {
        return jpaRepository.countByPlanIdAndEstado(planId, EstadoAsignacion.ACTIVA);
    }
}
