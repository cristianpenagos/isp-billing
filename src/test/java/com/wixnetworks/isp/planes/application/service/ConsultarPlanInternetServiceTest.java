package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarPlanInternetServiceTest {

    @Mock private PlanInternetRepository repository;
    private ConsultarPlanInternetService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarPlanInternetService(repository);
    }

    @Test
    @DisplayName("Obtiene plan por id")
    void obtienePorId() {
        PlanInternet plan = PlanInternet.crear("Plan", "desc",
                Dinero.de(50000), VelocidadInternet.de(50, 10));
        when(repository.buscarPorId(plan.id())).thenReturn(Optional.of(plan));

        PlanInternet result = service.obtenerPorId(plan.id());

        assertThat(result).isEqualTo(plan);
    }

    @Test
    @DisplayName("Lanza RecursoNoEncontrado si no existe")
    void falloSiNoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId(id))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Lista activos filtrando por EstadoPlan.ACTIVO")
    void listaActivos() {
        PlanInternet p1 = PlanInternet.crear("Plan 1", null,
                Dinero.de(50000), VelocidadInternet.de(50, 10));
        when(repository.listarPorEstado(EstadoPlan.ACTIVO)).thenReturn(List.of(p1));

        List<PlanInternet> activos = service.listarActivos();

        assertThat(activos).containsExactly(p1);
    }

    @Test
    @DisplayName("Lista todos los planes")
    void listaTodos() {
        PlanInternet p1 = PlanInternet.crear("Plan 1", null,
                Dinero.de(50000), VelocidadInternet.de(50, 10));
        PlanInternet p2 = PlanInternet.crear("Plan 2", null,
                Dinero.de(80000), VelocidadInternet.de(100, 20));
        when(repository.listarTodos()).thenReturn(List.of(p1, p2));

        List<PlanInternet> todos = service.listarTodos();

        assertThat(todos).hasSize(2);
    }
}
