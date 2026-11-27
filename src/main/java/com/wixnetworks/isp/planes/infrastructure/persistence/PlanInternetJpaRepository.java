package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA Repository para PlanInternetJpaEntity.
 *
 * NO es el PlanInternetRepository del dominio. Es un componente
 * interno de infraestructura que el adapter usa.
 *
 * NO expone metodos de borrado: los planes solo se DESCONTINUAN.
 */
@Repository
public interface PlanInternetJpaRepository extends JpaRepository<PlanInternetJpaEntity, UUID> {

    List<PlanInternetJpaEntity> findByEstado(EstadoPlan estado);
}