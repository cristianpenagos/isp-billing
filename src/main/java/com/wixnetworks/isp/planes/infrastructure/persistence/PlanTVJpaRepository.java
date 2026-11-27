package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlanTVJpaRepository extends JpaRepository<PlanTVJpaEntity, UUID> {

    List<PlanTVJpaEntity> findByEstado(EstadoPlan estado);
}
