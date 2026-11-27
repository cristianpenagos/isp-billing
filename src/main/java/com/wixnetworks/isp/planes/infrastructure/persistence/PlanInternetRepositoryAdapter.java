package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter que implementa PlanInternetRepository (puerto de salida) usando JPA.
 */
@Component
public class PlanInternetRepositoryAdapter implements PlanInternetRepository {

    private final PlanInternetJpaRepository jpaRepository;
    private final PlanInternetJpaMapper mapper;

    public PlanInternetRepositoryAdapter(PlanInternetJpaRepository jpaRepository,
                                         PlanInternetJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public PlanInternet guardar(PlanInternet plan) {
        PlanInternetJpaEntity entity = mapper.aEntity(plan);
        PlanInternetJpaEntity guardada = jpaRepository.save(entity);
        return mapper.aDominio(guardada);
    }

    @Override
    public Optional<PlanInternet> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(mapper::aDominio);
    }

    @Override
    public List<PlanInternet> listarTodos() {
        return jpaRepository.findAll().stream()
                .map(mapper::aDominio)
                .toList();
    }

    @Override
    public List<PlanInternet> listarPorEstado(EstadoPlan estado) {
        return jpaRepository.findByEstado(estado).stream()
                .map(mapper::aDominio)
                .toList();
    }

    @Override
    public boolean existeConId(UUID id) {
        return jpaRepository.existsById(id);
    }
}