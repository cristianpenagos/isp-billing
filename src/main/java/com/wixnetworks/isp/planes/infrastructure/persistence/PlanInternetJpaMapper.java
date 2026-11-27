package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.springframework.stereotype.Component;

/**
 * Mapper entre aggregate PlanInternet (dominio) y PlanInternetJpaEntity (persistencia).
 *
 * Al cargar de BD: aDominio() usa PlanInternet.reconstruir() (respeta datos)
 * Al guardar: aEntity() aplana value objects a columnas
 */
@Component
public class PlanInternetJpaMapper {

    public PlanInternetJpaEntity aEntity(PlanInternet plan) {
        return new PlanInternetJpaEntity(
                plan.id(),
                plan.nombre(),
                plan.descripcion().orElse(null),
                plan.precioMensual().valor(),
                plan.velocidad().bajadaMbps(),
                plan.velocidad().subidaMbps(),
                plan.estado(),
                plan.fechaCreacion()
        );
    }

    public PlanInternet aDominio(PlanInternetJpaEntity entity) {
        return PlanInternet.reconstruir(
                entity.getId(),
                entity.getNombre(),
                entity.getDescripcion(),
                Dinero.de(entity.getPrecioMensual()),
                VelocidadInternet.de(
                        entity.getVelocidadBajadaMbps(),
                        entity.getVelocidadSubidaMbps()
                ),
                entity.getEstado(),
                entity.getFechaCreacion()
        );
    }
}