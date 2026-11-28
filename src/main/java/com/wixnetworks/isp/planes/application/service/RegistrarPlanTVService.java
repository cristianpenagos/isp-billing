package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

public class RegistrarPlanTVService implements RegistrarPlanTVUseCase {

    private final PlanTVRepository repository;

    public RegistrarPlanTVService(PlanTVRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanTV ejecutar(RegistrarPlanTVCommand comando) {
        Dinero precio = Dinero.de(comando.precioMensual());

        PlanTV nuevo = PlanTV.crear(
                comando.nombre(),
                comando.descripcion(),
                precio,
                comando.cantidadCanales(),
                comando.incluyeHD(),
                comando.proveedor(),
                comando.dispositivosSimultaneos()
        );

        return repository.guardar(nuevo);
    }
}
