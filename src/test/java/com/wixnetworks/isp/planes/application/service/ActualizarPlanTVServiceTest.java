package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanTVUseCase.CambiarDatosPlanTVCommand;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActualizarPlanTVServiceTest {

    @Mock private PlanTVRepository repository;
    private ActualizarPlanTVService service;

    private PlanTV planExistente;

    @BeforeEach
    void setUp() {
        service = new ActualizarPlanTVService(repository);
        planExistente = PlanTV.crear(
                "Plan TV Original", null,
                Dinero.de(45000), 80, false, "Claro TV", 2
        );
    }

    @Test
    @DisplayName("Cambia precio y canales en una sola operacion")
    void cambiaDatos() {
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        CambiarDatosPlanTVCommand cmd = new CambiarDatosPlanTVCommand(
                planExistente.id(), null, null, BigDecimal.valueOf(55000),
                120, true, null, null
        );

        PlanTV actualizado = service.cambiarDatos(cmd);

        assertThat(actualizado.precioMensual()).isEqualTo(Dinero.de(55000));
        assertThat(actualizado.cantidadCanales()).isEqualTo(120);
        assertThat(actualizado.incluyeHD()).isTrue();
        assertThat(actualizado.proveedor()).isEqualTo("Claro TV");
    }

    @Test
    @DisplayName("Permite setear incluyeHD a false explicitamente (Boolean no boolean)")
    void permiteFalseExplicito() {
        PlanTV conHD = PlanTV.crear("Plan HD", null,
                Dinero.de(60000), 80, true, "Claro TV", 2);
        when(repository.buscarPorId(conHD.id())).thenReturn(Optional.of(conHD));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        CambiarDatosPlanTVCommand cmd = new CambiarDatosPlanTVCommand(
                conHD.id(), null, null, null, null, false, null, null
        );

        PlanTV actualizado = service.cambiarDatos(cmd);

        assertThat(actualizado.incluyeHD()).isFalse();
    }

    @Test
    @DisplayName("Descontinua un plan TV")
    void descontinua() {
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        PlanTV result = service.descontinuar(planExistente.id());

        assertThat(result.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
    }

    @Test
    @DisplayName("Reactiva un plan TV descontinuado")
    void reactiva() {
        planExistente.descontinuar();
        when(repository.buscarPorId(planExistente.id())).thenReturn(Optional.of(planExistente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        PlanTV result = service.reactivar(planExistente.id());

        assertThat(result.estado()).isEqualTo(EstadoPlan.ACTIVO);
    }

    @Test
    @DisplayName("Lanza RecursoNoEncontrado si el plan TV no existe")
    void falloSiNoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.descontinuar(id))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
