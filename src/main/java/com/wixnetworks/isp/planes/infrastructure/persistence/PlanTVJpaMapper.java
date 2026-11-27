package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.springframework.stereotype.Component;

@Component
public class PlanTVJpaMapper {

    public PlanTVJpaEntity aEntity(PlanTV plan) {
        return new PlanTVJpaEntity(
            plan.id(),
            plan.nombre(),
            plan.descripcion().orElse(null),
            plan.precioMensual().valor(),
            plan.cantidadCanales(),
            plan.incluyeHD(),
            plan.proveedor(),
            plan.dispositivosSimultaneos(),
            plan.estado(),
            plan.fechaCreacion()
        );
    }

    public PlanTV aDominio(PlanTVJpaEntity entity) {
        return PlanTV.reconstruir(
            entity.getId(),
            entity.getNombre(),
            entity.getDescripcion(),
            Dinero.de(entity.getPrecioMensual()),
            entity.getCantidadCanales(),
            entity.isIncluyeHD(),
            entity.getProveedor(),
            entity.getDispositivosSimultaneos(),
            entity.getEstado(),
            entity.getFechaCreacion()
        );
    }
}
