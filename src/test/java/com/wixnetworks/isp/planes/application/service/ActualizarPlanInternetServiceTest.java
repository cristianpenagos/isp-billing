package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanInternetUseCase.CambiarDatosPlanInternetCommand;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActualizarPlanInternetServiceTest {

    @Mock private PlanInternetRepository repository;
    private ActualizarPlanInternetService service;

    private PlanInternet planExistente;

    @BeforeEach
    void setUp() {
        service = new ActualizarPlanInternetService(repository);
        planExistente = PlanInternet.crear(
                "Plan Original", "desc",
                Dinero.de(50000), VelocidadInternet.de(50, 10)
        );
    }

    @Test
    @DisplayName("Cambia el precio del plan")
    void cambiaPrecio() {
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        CambiarDatosPlanInternetCommand cmd = new CambiarDatosPlanInternetCommand(
                planExistente.id(), null, null, BigDecimal.valueOf(99000), null, null
        );

        PlanInternet actualizado = service.cambiarDatos(cmd);

        assertThat(actualizado.precioMensual()).isEqualTo(Dinero.de(99000));
        assertThat(actualizado.nombre()).isEqualTo("Plan Original");
    }

    @Test
    @DisplayName("Cambia velocidad solo si ambas vienen")
    void cambiaVelocidadAmbas() {
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        CambiarDatosPlanInternetCommand cmd = new CambiarDatosPlanInternetCommand(
                planExistente.id(), null, null, null, 100, 20
        );

        PlanInternet actualizado = service.cambiarDatos(cmd);

        assertThat(actualizado.velocidad().bajadaMbps()).isEqualTo(100);
        assertThat(actualizado.velocidad().subidaMbps()).isEqualTo(20);
    }

    @Test
    @DisplayName("Descontinua un plan ACTIVO")
    void descontinuaPlan() {
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        PlanInternet descontinuado = service.descontinuar(planExistente.id());

        assertThat(descontinuado.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
        verify(repository).guardar(any(PlanInternet.class));
    }

    @Test
    @DisplayName("Reactiva un plan DESCONTINUADO")
    void reactivaPlan() {
        planExistente.descontinuar();
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        PlanInternet reactivado = service.reactivar(planExistente.id());

        assertThat(reactivado.estado()).isEqualTo(EstadoPlan.ACTIVO);
    }

    @Test
    @DisplayName("Lanza RecursoNoEncontrado si el plan no existe")
    void falloSiNoExiste() {
        UUID idInexistente = UUID.randomUUID();
        when(repository.buscarPorId(idInexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.descontinuar(idInexistente))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining(idInexistente.toString());
    }
}
