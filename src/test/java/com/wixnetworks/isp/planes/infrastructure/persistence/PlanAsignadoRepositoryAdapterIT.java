package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.clientes.domain.model.Cliente;
import com.wixnetworks.isp.clientes.domain.port.out.ClienteRepository;
import com.wixnetworks.isp.clientes.infrastructure.persistence.AbstractPostgresIT;
import com.wixnetworks.isp.planes.domain.model.EstadoAsignacion;
import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.shared.domain.valueobject.Cedula;
import com.wixnetworks.isp.shared.domain.valueobject.Direccion;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import com.wixnetworks.isp.shared.domain.valueobject.Email;
import com.wixnetworks.isp.shared.domain.valueobject.Telefono;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test IT del PlanAsignadoRepositoryAdapter.
 *
 * IMPORTANTE: como hay FK dura entre planes_asignados.cliente_id
 * y clientes.id, cada test debe crear un Cliente REAL antes de
 * asignarle un plan. Reutilizamos ClienteRepository para esto.
 */
@SpringBootTest
@Transactional
class PlanAsignadoRepositoryAdapterIT extends AbstractPostgresIT {

    @Autowired
    private PlanAsignadoRepositoryAdapter adapter;

    @Autowired
    private ClienteRepository clienteRepository;

    private Cliente clienteExistente;
    private UUID planIdInternet;

    @BeforeEach
    void setUp() {
        // Crear cliente real para respetar la FK
        clienteExistente = Cliente.registrar(
            "WX-00500",
            Cedula.de("77777777"),
            "Cliente Para Tests",
            Telefono.de("3101234567"),
            Email.de("tests@wix.com"),
            Direccion.de("Calle Test", "Centro", "Medellin")
        );
        clienteRepository.guardar(clienteExistente);

        // UUID ficticio para planId (no hay FK, no se verifica)
        planIdInternet = UUID.randomUUID();
    }

    @Test
    @DisplayName("Guarda y recupera una asignacion ACTIVA")
    void guardaYRecuperaActiva() {
        PlanAsignado asignacion = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, planIdInternet,
            Dinero.de(87900), LocalDate.of(2026, 12, 1)
        );

        adapter.guardar(asignacion);

        Optional<PlanAsignado> recuperada = adapter.buscarPorId(asignacion.id());
        assertThat(recuperada).isPresent();
        assertThat(recuperada.get().clienteId()).isEqualTo(clienteExistente.id());
        assertThat(recuperada.get().tipoServicio()).isEqualTo(TipoServicio.INTERNET);
        assertThat(recuperada.get().precioCongelado()).isEqualTo(Dinero.de(87900));
        assertThat(recuperada.get().estado()).isEqualTo(EstadoAsignacion.ACTIVA);
        assertThat(recuperada.get().fechaCancelacion()).isEmpty();
    }

    @Test
    @DisplayName("Persiste cancelacion con fechaCancelacion")
    void persisteCancelacion() {
        PlanAsignado asignacion = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, planIdInternet,
            Dinero.de(87900), LocalDate.of(2026, 12, 1)
        );
        adapter.guardar(asignacion);

        PlanAsignado cargada = adapter.buscarPorId(asignacion.id()).orElseThrow();
        cargada.cancelar();
        adapter.guardar(cargada);

        PlanAsignado recargada = adapter.buscarPorId(asignacion.id()).orElseThrow();
        assertThat(recargada.estaCancelada()).isTrue();
        assertThat(recargada.fechaCancelacion()).contains(LocalDate.now());
    }

    @Test
    @DisplayName("Lista asignaciones por cliente (activas y canceladas)")
    void listaPorCliente() {
        PlanAsignado internet = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, UUID.randomUUID(),
            Dinero.de(87900), LocalDate.now()
        );
        PlanAsignado tv = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.TV, UUID.randomUUID(),
            Dinero.de(55000), LocalDate.now()
        );
        adapter.guardar(internet);
        adapter.guardar(tv);

        List<PlanAsignado> asignaciones = adapter.listarPorCliente(clienteExistente.id());
        assertThat(asignaciones).hasSize(2);
    }

    @Test
    @DisplayName("Lista solo asignaciones ACTIVAS por cliente")
    void listaActivasPorCliente() {
        PlanAsignado activa = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, UUID.randomUUID(),
            Dinero.de(87900), LocalDate.now()
        );
        PlanAsignado cancelada = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.TV, UUID.randomUUID(),
            Dinero.de(55000), LocalDate.now()
        );
        adapter.guardar(activa);
        adapter.guardar(cancelada);

        PlanAsignado cargada = adapter.buscarPorId(cancelada.id()).orElseThrow();
        cargada.cancelar();
        adapter.guardar(cargada);

        List<PlanAsignado> activas = adapter.listarActivasPorCliente(clienteExistente.id());
        assertThat(activas).hasSize(1);
        assertThat(activas.get(0).tipoServicio()).isEqualTo(TipoServicio.INTERNET);
    }

    @Test
    @DisplayName("Lista por tipo de servicio")
    void listaPorTipoServicio() {
        PlanAsignado internet = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, UUID.randomUUID(),
            Dinero.de(87900), LocalDate.now()
        );
        PlanAsignado tv = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.TV, UUID.randomUUID(),
            Dinero.de(55000), LocalDate.now()
        );
        adapter.guardar(internet);
        adapter.guardar(tv);

        List<PlanAsignado> solosInternet = adapter.listarPorTipoServicio(TipoServicio.INTERNET);
        List<PlanAsignado> solosTV = adapter.listarPorTipoServicio(TipoServicio.TV);

        assertThat(solosInternet).hasSize(1);
        assertThat(solosTV).hasSize(1);
    }

    @Test
    @DisplayName("Cuenta asignaciones activas por planId")
    void cuentaAsignacionesActivasPorPlan() {
        UUID planCompartido = UUID.randomUUID();

        PlanAsignado uno = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, planCompartido,
            Dinero.de(87900), LocalDate.now()
        );
        adapter.guardar(uno);

        long conteo = adapter.contarAsignacionesActivasPorPlan(planCompartido);
        assertThat(conteo).isEqualTo(1);

        long conteoOtro = adapter.contarAsignacionesActivasPorPlan(UUID.randomUUID());
        assertThat(conteoOtro).isEqualTo(0);
    }

    @Test
    @DisplayName("Precio congelado se persiste correctamente")
    void precioCongeladoSePersisteCorrectamente() {
        Dinero precioEspecial = Dinero.de(99999);
        PlanAsignado asignacion = PlanAsignado.crear(
            clienteExistente.id(), TipoServicio.INTERNET, planIdInternet,
            precioEspecial, LocalDate.now()
        );
        adapter.guardar(asignacion);

        PlanAsignado recuperada = adapter.buscarPorId(asignacion.id()).orElseThrow();
        assertThat(recuperada.precioCongelado()).isEqualTo(precioEspecial);
    }
}
