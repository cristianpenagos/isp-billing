package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

/**
 * Implementacion de RegistrarPlanInternetUseCase.
 *
 * Responsabilidades:
 *  - Convertir primitivas del command a value objects (Dinero, VelocidadInternet)
 *  - Delegar la creacion del aggregate al factory PlanInternet.crear
 *  - Persistir
 */
public class RegistrarPlanInternetService implements RegistrarPlanInternetUseCase {

    private final PlanInternetRepository repository;

    public RegistrarPlanInternetService(PlanInternetRepository repository) {
        this.repository = repository;
    }

    @Override
    public PlanInternet ejecutar(RegistrarPlanInternetCommand comando) {
        Dinero precio = Dinero.de(comando.precioMensual());
        VelocidadInternet velocidad = VelocidadInternet.de(
                comando.velocidadBajadaMbps(),
                comando.velocidadSubidaMbps()
        );

        PlanInternet nuevo = PlanInternet.crear(
                comando.nombre(),
                comando.descripcion(),
                precio,
                velocidad
        );

        return repository.guardar(nuevo);
    }
}
