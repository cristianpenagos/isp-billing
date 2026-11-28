package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarAsignacionServiceTest {

    @Mock private PlanAsignadoRepository repository;
    private ConsultarAsignacionService service;

    private UUID clienteId;

    @BeforeEach
    void setUp() {
        service = new ConsultarAsignacionService(repository);
        clienteId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Obtiene asignacion por id")
    void obtienePorId() {
        PlanAsignado asignacion = PlanAsignado.crear(
                clienteId, TipoServicio.INTERNET, UUID.randomUUID(),
                Dinero.de(87900), LocalDate.now()
        );
        when(repository.buscarPorId(asignacion.id())).thenReturn(Optional.of(asignacion));

        PlanAsignado result = service.obtenerPorId(asignacion.id());

        assertThat(result).isEqualTo(asignacion);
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
    @DisplayName("Lista por cliente (activas y canceladas)")
    void listaPorCliente() {
        PlanAsignado a = PlanAsignado.crear(clienteId, TipoServicio.INTERNET,
                UUID.randomUUID(), Dinero.de(87900), LocalDate.now());
        PlanAsignado b = PlanAsignado.crear(clienteId, TipoServicio.TV,
                UUID.randomUUID(), Dinero.de(45000), LocalDate.now());
        when(repository.listarPorCliente(clienteId)).thenReturn(List.of(a, b));

        List<PlanAsignado> result = service.listarPorCliente(clienteId);

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Lista activas por cliente")
    void listaActivasPorCliente() {
        PlanAsignado activa = PlanAsignado.crear(clienteId, TipoServicio.INTERNET,
                UUID.randomUUID(), Dinero.de(87900), LocalDate.now());
        when(repository.listarActivasPorCliente(clienteId)).thenReturn(List.of(activa));

        List<PlanAsignado> result = service.listarActivasPorCliente(clienteId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).estaActiva()).isTrue();
    }

    @Test
    @DisplayName("Lista por tipo de servicio")
    void listaPorTipo() {
        PlanAsignado internet = PlanAsignado.crear(clienteId, TipoServicio.INTERNET,
                UUID.randomUUID(), Dinero.de(87900), LocalDate.now());
        when(repository.listarPorTipoServicio(TipoServicio.INTERNET)).thenReturn(List.of(internet));

        List<PlanAsignado> result = service.listarPorTipoServicio(TipoServicio.INTERNET);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).tipoServicio()).isEqualTo(TipoServicio.INTERNET);
    }
}
