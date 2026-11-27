package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.springframework.stereotype.Component;

@Component
public class PlanAsignadoJpaMapper {

    public PlanAsignadoJpaEntity aEntity(PlanAsignado asignacion) {
        return new PlanAsignadoJpaEntity(
            asignacion.id(),
            asignacion.clienteId(),
            asignacion.tipoServicio(),
            asignacion.planId(),
            asignacion.precioCongelado().valor(),
            asignacion.fechaInicio(),
            asignacion.estado(),
            asignacion.fechaCancelacion().orElse(null),
            asignacion.fechaRegistro()
        );
    }

    public PlanAsignado aDominio(PlanAsignadoJpaEntity entity) {
        return PlanAsignado.reconstruir(
            entity.getId(),
            entity.getClienteId(),
            entity.getTipoServicio(),
            entity.getPlanId(),
            Dinero.de(entity.getPrecioCongelado()),
            entity.getFechaInicio(),
            entity.getEstado(),
            entity.getFechaCancelacion(),  // puede ser null
            entity.getFechaRegistro()
        );
    }
}
