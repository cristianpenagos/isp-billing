package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase.RegistrarPlanInternetCommand;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarPlanInternetServiceTest {

    @Mock private PlanInternetRepository repository;
    private RegistrarPlanInternetService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarPlanInternetService(repository);
    }

    @Test
    @DisplayName("Registra un plan valido y lo persiste")
    void registraPlanValido() {
        when(repository.guardar(any(PlanInternet.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistrarPlanInternetCommand cmd = new RegistrarPlanInternetCommand(
                "Plan Hogar 50", "Para hogares", BigDecimal.valueOf(87900), 50, 10
        );

        PlanInternet plan = service.ejecutar(cmd);

        assertThat(plan.nombre()).isEqualTo("Plan Hogar 50");
        assertThat(plan.precioMensual()).isEqualTo(Dinero.de(87900));
        assertThat(plan.velocidad().bajadaMbps()).isEqualTo(50);
        assertThat(plan.velocidad().subidaMbps()).isEqualTo(10);
        verify(repository).guardar(any(PlanInternet.class));
    }

    @Test
    @DisplayName("Rechaza plan con precio cero")
    void rechazaPrecioCero() {
        RegistrarPlanInternetCommand cmd = new RegistrarPlanInternetCommand(
                "Plan X", "desc", BigDecimal.ZERO, 50, 10
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(DatoInvalidoException.class);
    }

    @Test
    @DisplayName("Rechaza subida mayor que bajada")
    void rechazaSubidaMayorQueBajada() {
        RegistrarPlanInternetCommand cmd = new RegistrarPlanInternetCommand(
                "Plan X", null, BigDecimal.valueOf(50000), 10, 50
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(DatoInvalidoException.class);
    }
}
