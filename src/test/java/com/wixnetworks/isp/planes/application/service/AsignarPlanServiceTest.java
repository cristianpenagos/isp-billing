package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.clientes.domain.model.Cliente;
import com.wixnetworks.isp.clientes.domain.port.out.ClienteRepository;
import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase.AsignarPlanCommand;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.planes.domain.port.out.PlanInternetRepository;
import com.wixnetworks.isp.planes.domain.port.out.PlanTVRepository;
import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Cedula;
import com.wixnetworks.isp.shared.domain.valueobject.Direccion;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import com.wixnetworks.isp.shared.domain.valueobject.Email;
import com.wixnetworks.isp.shared.domain.valueobject.Telefono;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsignarPlanServiceTest {

    @Mock private PlanAsignadoRepository asignadoRepository;
    @Mock private PlanInternetRepository planInternetRepository;
    @Mock private PlanTVRepository planTVRepository;
    @Mock private ClienteRepository clienteRepository;

    private AsignarPlanService service;

    private Cliente cliente;
    private PlanInternet planInternet;
    private PlanTV planTV;

    @BeforeEach
    void setUp() {
        service = new AsignarPlanService(
                asignadoRepository, planInternetRepository,
                planTVRepository, clienteRepository
        );

        cliente = Cliente.registrar(
                "WX-99999",
                Cedula.de("12345678"),
                "Cliente de Prueba",
                Telefono.de("3101234567"),
                Email.de("test@wix.com"),
                Direccion.de("Calle 1", "Centro", "Medellin")
        );

        planInternet = PlanInternet.crear(
                "Plan Internet 50", "desc",
                Dinero.de(87900), VelocidadInternet.de(50, 10)
        );

        planTV = PlanTV.crear(
                "Plan TV 80", null,
                Dinero.de(45000), 80, false, "Claro TV", 2
        );
    }

    @Test
    @DisplayName("Asigna plan Internet con precio congelado del plan")
    void asignaInternetOK() {
        when(clienteRepository.buscarPorId(cliente.id())).thenReturn(Optional.of(cliente));
        when(planInternetRepository.buscarPorId(planInternet.id())).thenReturn(Optional.of(planInternet));
        when(asignadoRepository.listarActivasPorCliente(cliente.id())).thenReturn(List.of());
        when(asignadoRepository.guardar(any(PlanAsignado.class))).thenAnswer(inv -> inv.getArgument(0));

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                cliente.id(), TipoServicio.INTERNET, planInternet.id(),
                LocalDate.of(2026, 12, 1)
        );

        PlanAsignado result = service.ejecutar(cmd);

        assertThat(result.clienteId()).isEqualTo(cliente.id());
        assertThat(result.planId()).isEqualTo(planInternet.id());
        assertThat(result.tipoServicio()).isEqualTo(TipoServicio.INTERNET);
        assertThat(result.precioCongelado()).isEqualTo(Dinero.de(87900));
        verify(asignadoRepository).guardar(any(PlanAsignado.class));
    }

    @Test
    @DisplayName("Asigna plan TV con precio congelado del plan")
    void asignaTVOK() {
        when(clienteRepository.buscarPorId(cliente.id())).thenReturn(Optional.of(cliente));
        when(planTVRepository.buscarPorId(planTV.id())).thenReturn(Optional.of(planTV));
        when(asignadoRepository.listarActivasPorCliente(cliente.id())).thenReturn(List.of());
        when(asignadoRepository.guardar(any(PlanAsignado.class))).thenAnswer(inv -> inv.getArgument(0));

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                cliente.id(), TipoServicio.TV, planTV.id(),
                LocalDate.of(2026, 12, 1)
        );

        PlanAsignado result = service.ejecutar(cmd);

        assertThat(result.tipoServicio()).isEqualTo(TipoServicio.TV);
        assertThat(result.precioCongelado()).isEqualTo(Dinero.de(45000));
    }

    @Test
    @DisplayName("Lanza RecursoNoEncontrado si el cliente no existe")
    void falloSiClienteNoExiste() {
        UUID idInexistente = UUID.randomUUID();
        when(clienteRepository.buscarPorId(idInexistente)).thenReturn(Optional.empty());

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                idInexistente, TipoServicio.INTERNET, UUID.randomUUID(),
                LocalDate.now()
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("cliente");
        verify(asignadoRepository, never()).guardar(any());
    }

    @Test
    @DisplayName("Lanza RecursoNoEncontrado si el plan Internet no existe")
    void falloSiPlanInternetNoExiste() {
        when(clienteRepository.buscarPorId(cliente.id())).thenReturn(Optional.of(cliente));
        UUID planInexistente = UUID.randomUUID();
        when(planInternetRepository.buscarPorId(planInexistente)).thenReturn(Optional.empty());

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                cliente.id(), TipoServicio.INTERNET, planInexistente, LocalDate.now()
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Internet");
    }

    @Test
    @DisplayName("Lanza ConflictoEstado si el plan Internet esta DESCONTINUADO")
    void falloSiPlanInternetDescontinuado() {
        planInternet.descontinuar();
        when(clienteRepository.buscarPorId(cliente.id())).thenReturn(Optional.of(cliente));
        when(planInternetRepository.buscarPorId(planInternet.id())).thenReturn(Optional.of(planInternet));

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                cliente.id(), TipoServicio.INTERNET, planInternet.id(), LocalDate.now()
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(ConflictoEstadoException.class)
                .hasMessageContaining("DESCONTINUADO");
    }

    @Test
    @DisplayName("Lanza ConflictoEstado si el cliente ya tiene activa del mismo tipo")
    void falloSiDuplicadoDelMismoTipo() {
        PlanAsignado yaActiva = PlanAsignado.crear(
                cliente.id(), TipoServicio.INTERNET, UUID.randomUUID(),
                Dinero.de(80000), LocalDate.of(2026, 11, 1)
        );
        when(clienteRepository.buscarPorId(cliente.id())).thenReturn(Optional.of(cliente));
        when(planInternetRepository.buscarPorId(planInternet.id())).thenReturn(Optional.of(planInternet));
        when(asignadoRepository.listarActivasPorCliente(cliente.id())).thenReturn(List.of(yaActiva));

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                cliente.id(), TipoServicio.INTERNET, planInternet.id(), LocalDate.now()
        );

        assertThatThrownBy(() -> service.ejecutar(cmd))
                .isInstanceOf(ConflictoEstadoException.class)
                .hasMessageContaining("INTERNET");
    }

    @Test
    @DisplayName("Permite asignar TV aunque el cliente ya tenga Internet (tipos distintos)")
    void permiteTiposDistintos() {
        PlanAsignado internetActivo = PlanAsignado.crear(
                cliente.id(), TipoServicio.INTERNET, UUID.randomUUID(),
                Dinero.de(80000), LocalDate.of(2026, 11, 1)
        );
        when(clienteRepository.buscarPorId(cliente.id())).thenReturn(Optional.of(cliente));
        when(planTVRepository.buscarPorId(planTV.id())).thenReturn(Optional.of(planTV));
        when(asignadoRepository.listarActivasPorCliente(cliente.id())).thenReturn(List.of(internetActivo));
        when(asignadoRepository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        AsignarPlanCommand cmd = new AsignarPlanCommand(
                cliente.id(), TipoServicio.TV, planTV.id(), LocalDate.now()
        );

        PlanAsignado result = service.ejecutar(cmd);

        assertThat(result.tipoServicio()).isEqualTo(TipoServicio.TV);
    }
}
