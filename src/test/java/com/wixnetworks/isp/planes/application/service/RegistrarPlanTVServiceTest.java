package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase.RegistrarPlanTVCommand;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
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
class RegistrarPlanTVServiceTest {

    @Mock private PlanTVRepository repository;
    private RegistrarPlanTVService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarPlanTVService(repository);
    }

    @Test
    @DisplayName("Registra un plan TV valido")
    void registraPlanValido() {
        when(repository.guardar(any(PlanTV.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistrarPlanTVCommand cmd = new RegistrarPlanTVCommand(
                "Plan TV Basico", "80 canales",
                BigDecimal.valueOf(45000), 80, false, "Claro TV", 2
        );

        PlanTV plan = service.ejecutar(cmd);

        assertThat(plan.nombre()).isEqualTo("Plan TV Basico");
        assertThat(plan.cantidadCanales()).isEqualTo(80);
        assertThat(plan.incluyeHD()).isFalse();
        assertThat(plan.proveedor()).isEqualTo("Claro TV");
        assertThat(plan.dispositivosSimultaneos()).isEqualTo(2);
        assertThat(plan.precioMensual()).isEqualTo(Dinero.de(45000));
        verify(repository).guardar(any(PlanTV.class));
    }

    @Test
    @DisplayName("Rechaza canales fuera de rango")
    void rechazaCanalesInvalidos() {
        RegistrarPlanTVCommand cmd = new RegistrarPlanTVCommand(
                "Plan TV", null, BigDecimal.valueOf(45000),
                0, false, "Claro TV", 2
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(DatoInvalidoException.class);
    }

    @Test
    @DisplayName("Rechaza proveedor vacio")
    void rechazaProveedorVacio() {
        RegistrarPlanTVCommand cmd = new RegistrarPlanTVCommand(
                "Plan TV", null, BigDecimal.valueOf(45000),
                80, false, "", 2
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(DatoInvalidoException.class);
    }
}
