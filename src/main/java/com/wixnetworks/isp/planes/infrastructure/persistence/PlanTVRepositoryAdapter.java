package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PlanTVRepositoryAdapter implements PlanTVRepository {

    private final PlanTVJpaRepository jpaRepository;
    private final PlanTVJpaMapper mapper;

    public PlanTVRepositoryAdapter(PlanTVJpaRepository jpaRepository,
                                     PlanTVJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public PlanTV guardar(PlanTV plan) {
        PlanTVJpaEntity entity = mapper.aEntity(plan);
        return mapper.aDominio(jpaRepository.save(entity));
    }

    @Override
    public Optional<PlanTV> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(mapper::aDominio);
    }

    @Override
    public List<PlanTV> listarTodos() {
        return jpaRepository.findAll().stream().map(mapper::aDominio).toList();
    }

    @Override
    public List<PlanTV> listarPorEstado(EstadoPlan estado) {
        return jpaRepository.findByEstado(estado).stream().map(mapper::aDominio).toList();
    }

    @Override
    public boolean existeConId(UUID id) {
        return jpaRepository.existsById(id);
    }
}
