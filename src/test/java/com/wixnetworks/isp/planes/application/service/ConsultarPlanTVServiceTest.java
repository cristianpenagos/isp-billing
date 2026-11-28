package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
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
class ConsultarPlanTVServiceTest {

    @Mock private PlanTVRepository repository;
    private ConsultarPlanTVService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarPlanTVService(repository);
    }

    @Test
    @DisplayName("Obtiene plan TV por id")
    void obtienePorId() {
        PlanTV plan = PlanTV.crear("Plan TV", null,
                Dinero.de(45000), 80, false, "Claro TV", 2);
        when(repository.buscarPorId(plan.id())).thenReturn(Optional.of(plan));

        PlanTV result = service.obtenerPorId(plan.id());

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
    @DisplayName("Lista activos")
    void listaActivos() {
        PlanTV plan = PlanTV.crear("Plan TV", null,
                Dinero.de(45000), 80, false, "Claro TV", 2);
        when(repository.listarPorEstado(EstadoPlan.ACTIVO)).thenReturn(List.of(plan));

        List<PlanTV> activos = service.listarActivos();

        assertThat(activos).containsExactly(plan);
    }

    @Test
    @DisplayName("Lista todos")
    void listaTodos() {
        PlanTV plan = PlanTV.crear("Plan TV", null,
                Dinero.de(45000), 80, false, "Claro TV", 2);
        when(repository.listarTodos()).thenReturn(List.of(plan));

        List<PlanTV> todos = service.listarTodos();

        assertThat(todos).hasSize(1);
    }
}
