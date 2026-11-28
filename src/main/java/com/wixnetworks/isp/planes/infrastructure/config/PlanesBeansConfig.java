package com.wixnetworks.isp.planes.infrastructure.config;

import com.wixnetworks.isp.clientes.domain.port.out.ClienteRepository;
import com.wixnetworks.isp.planes.application.service.ActualizarAsignacionService;
import com.wixnetworks.isp.planes.application.service.ActualizarPlanInternetService;
import com.wixnetworks.isp.planes.application.service.ActualizarPlanTVService;
import com.wixnetworks.isp.planes.application.service.AsignarPlanService;
import com.wixnetworks.isp.planes.application.service.ConsultarAsignacionService;
import com.wixnetworks.isp.planes.application.service.ConsultarPlanInternetService;
import com.wixnetworks.isp.planes.application.service.ConsultarPlanTVService;
import com.wixnetworks.isp.planes.application.service.RegistrarPlanInternetService;
import com.wixnetworks.isp.planes.application.service.RegistrarPlanTVService;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarAsignacionUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarAsignacionUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cableado de la capa de aplicacion del modulo Planes.
 *
 * Los services son POJOs sin anotaciones Spring. Aqui se les resuelven
 * sus dependencias y se exponen como beans implementando sus Use Cases.
 *
 * Spring inyectara automaticamente las implementaciones de los repositories
 * (anotadas con @Component en infrastructure/persistence) y tambien el
 * ClienteRepository del modulo Clientes (acoplamiento de dependencia entre
 * modulos - documentado como posible futuro refactor a puerto out propio).
 */
@Configuration
public class PlanesBeansConfig {

    // ============================================================
    // PlanInternet use cases
    // ============================================================

    @Bean
    public RegistrarPlanInternetUseCase registrarPlanInternetUseCase(
            PlanInternetRepository repository) {
        return new RegistrarPlanInternetService(repository);
    }

    @Bean
    public ActualizarPlanInternetUseCase actualizarPlanInternetUseCase(
            PlanInternetRepository repository) {
        return new ActualizarPlanInternetService(repository);
    }

    @Bean
    public ConsultarPlanInternetUseCase consultarPlanInternetUseCase(
            PlanInternetRepository repository) {
        return new ConsultarPlanInternetService(repository);
    }

    // ============================================================
    // PlanTV use cases
    // ============================================================

    @Bean
    public RegistrarPlanTVUseCase registrarPlanTVUseCase(
            PlanTVRepository repository) {
        return new RegistrarPlanTVService(repository);
    }

    @Bean
    public ActualizarPlanTVUseCase actualizarPlanTVUseCase(
            PlanTVRepository repository) {
        return new ActualizarPlanTVService(repository);
    }

    @Bean
    public ConsultarPlanTVUseCase consultarPlanTVUseCase(
            PlanTVRepository repository) {
        return new ConsultarPlanTVService(repository);
    }

    // ============================================================
    // PlanAsignado use cases
    // ============================================================

    @Bean
    public AsignarPlanUseCase asignarPlanUseCase(
            PlanAsignadoRepository asignadoRepository,
            PlanInternetRepository planInternetRepository,
            PlanTVRepository planTVRepository,
            ClienteRepository clienteRepository) {
        return new AsignarPlanService(
                asignadoRepository, planInternetRepository,
                planTVRepository, clienteRepository);
    }

    @Bean
    public ActualizarAsignacionUseCase actualizarAsignacionUseCase(
            PlanAsignadoRepository repository) {
        return new ActualizarAsignacionService(repository);
    }

    @Bean
    public ConsultarAsignacionUseCase consultarAsignacionUseCase(
            PlanAsignadoRepository repository) {
        return new ConsultarAsignacionService(repository);
    }
}
