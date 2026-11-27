package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.clientes.infrastructure.persistence.AbstractPostgresIT;
import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PlanTVRepositoryAdapterIT extends AbstractPostgresIT {

    @Autowired
    private PlanTVRepositoryAdapter adapter;

    private PlanTV planEjemplo;

    @BeforeEach
    void setUp() {
        planEjemplo = PlanTV.crear(
            "TV Premium",
            "Plan completo con canales deportivos",
            Dinero.de(55000),
            150,
            true,
            "Claro TV",
            3
        );
    }

    @Test
    @DisplayName("Guarda y recupera un plan de TV")
    void guardaYRecupera() {
        adapter.guardar(planEjemplo);

        Optional<PlanTV> encontrado = adapter.buscarPorId(planEjemplo.id());

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().nombre()).isEqualTo("TV Premium");
        assertThat(encontrado.get().cantidadCanales()).isEqualTo(150);
        assertThat(encontrado.get().incluyeHD()).isTrue();
        assertThat(encontrado.get().proveedor()).isEqualTo("Claro TV");
        assertThat(encontrado.get().dispositivosSimultaneos()).isEqualTo(3);
    }

    @Test
    @DisplayName("Persiste plan sin descripcion")
    void persisteSinDescripcion() {
        PlanTV sinDesc = PlanTV.crear(
            "Basico", null, Dinero.de(30000), 50, false, "DIRECTV", 1);
        adapter.guardar(sinDesc);

        Optional<PlanTV> recuperado = adapter.buscarPorId(sinDesc.id());
        assertThat(recuperado).isPresent();
        assertThat(recuperado.get().descripcion()).isEmpty();
    }

    @Test
    @DisplayName("Lista planes por estado")
    void listaPorEstado() {
        adapter.guardar(planEjemplo);

        PlanTV descontinuado = PlanTV.crear(
            "TV Antiguo", null, Dinero.de(35000), 50, false, "DIRECTV", 1);
        descontinuado.descontinuar();
        adapter.guardar(descontinuado);

        List<PlanTV> activos = adapter.listarPorEstado(EstadoPlan.ACTIVO);
        List<PlanTV> descontinuados = adapter.listarPorEstado(EstadoPlan.DESCONTINUADO);

        assertThat(activos).hasSize(1);
        assertThat(descontinuados).hasSize(1);
    }

    @Test
    @DisplayName("Actualiza al guardar de nuevo")
    void actualizaAlGuardar() {
        adapter.guardar(planEjemplo);

        PlanTV cargado = adapter.buscarPorId(planEjemplo.id()).orElseThrow();
        cargado.cambiarPrecio(Dinero.de(65000));
        cargado.cambiarCantidadCanales(200);
        adapter.guardar(cargado);

        PlanTV recargado = adapter.buscarPorId(planEjemplo.id()).orElseThrow();
        assertThat(recargado.precioMensual()).isEqualTo(Dinero.de(65000));
        assertThat(recargado.cantidadCanales()).isEqualTo(200);
    }

    @Test
    @DisplayName("Lista todos")
    void listaTodos() {
        adapter.guardar(planEjemplo);
        adapter.guardar(PlanTV.crear("TV Basico", null, Dinero.de(30000), 50, false, "DIRECTV", 1));

        List<PlanTV> todos = adapter.listarTodos();
        assertThat(todos).hasSize(2);
    }

    @Test
    @DisplayName("Verifica existencia por id")
    void verificaExistencia() {
        adapter.guardar(planEjemplo);

        assertThat(adapter.existeConId(planEjemplo.id())).isTrue();
        assertThat(adapter.existeConId(UUID.randomUUID())).isFalse();
    }
}
