package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoAsignacion;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlanAsignadoJpaRepository
    extends JpaRepository<PlanAsignadoJpaEntity, UUID> {

    List<PlanAsignadoJpaEntity> findByClienteId(UUID clienteId);

    List<PlanAsignadoJpaEntity> findByClienteIdAndEstado(UUID clienteId, EstadoAsignacion estado);

    List<PlanAsignadoJpaEntity> findByTipoServicio(TipoServicio tipoServicio);

    List<PlanAsignadoJpaEntity> findByEstado(EstadoAsignacion estado);

    long countByPlanIdAndEstado(UUID planId, EstadoAsignacion estado);
}
