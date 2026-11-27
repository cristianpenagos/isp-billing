package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.clientes.infrastructure.persistence.AbstractPostgresIT;
import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integracion del PlanInternetRepositoryAdapter.
 *
 * Reutiliza AbstractPostgresIT del modulo Clientes (dual mode:
 * Testcontainers en local, service container en CI).
 */
@SpringBootTest
@Transactional
class PlanInternetRepositoryAdapterIT extends AbstractPostgresIT {

    @Autowired
    private PlanInternetRepositoryAdapter adapter;

    private PlanInternet planEjemplo;

    @BeforeEach
    void setUp() {
        planEjemplo = PlanInternet.crear(
                "Hogar 100 megas",
                "Plan residencial estandar",
                Dinero.de(87900),
                VelocidadInternet.de(100, 20)
        );
    }

    @Test
    @DisplayName("Guarda y recupera un plan de internet")
    void guardaYRecupera() {
        adapter.guardar(planEjemplo);

        Optional<PlanInternet> encontrado = adapter.buscarPorId(planEjemplo.id());

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().nombre()).isEqualTo("Hogar 100 megas");
        assertThat(encontrado.get().precioMensual()).isEqualTo(Dinero.de(87900));
        assertThat(encontrado.get().velocidad().bajadaMbps()).isEqualTo(100);
        assertThat(encontrado.get().velocidad().subidaMbps()).isEqualTo(20);
        assertThat(encontrado.get().estado()).isEqualTo(EstadoPlan.ACTIVO);
    }

    @Test
    @DisplayName("Retorna vacio cuando el plan no existe")
    void retornaVacioSiNoExiste() {
        Optional<PlanInternet> encontrado = adapter.buscarPorId(java.util.UUID.randomUUID());
        assertThat(encontrado).isEmpty();
    }

    @Test
    @DisplayName("Lista todos los planes")
    void listaTodos() {
        adapter.guardar(planEjemplo);
        PlanInternet otro = PlanInternet.crear(
                "Basico 20", null, Dinero.de(45000), VelocidadInternet.de(20, 5));
        adapter.guardar(otro);

        List<PlanInternet> todos = adapter.listarTodos();

        assertThat(todos).hasSize(2);
    }

    @Test
    @DisplayName("Lista planes por estado")
    void listaPorEstado() {
        adapter.guardar(planEjemplo);

        PlanInternet descontinuado = PlanInternet.crear(
                "Antiguo", null, Dinero.de(50000), VelocidadInternet.de(50, 10));
        descontinuado.descontinuar();
        adapter.guardar(descontinuado);

        List<PlanInternet> activos = adapter.listarPorEstado(EstadoPlan.ACTIVO);
        List<PlanInternet> descontinuados = adapter.listarPorEstado(EstadoPlan.DESCONTINUADO);

        assertThat(activos).hasSize(1);
        assertThat(descontinuados).hasSize(1);
    }

    @Test
    @DisplayName("Actualiza estado al guardar de nuevo")
    void actualizaEstado() {
        adapter.guardar(planEjemplo);

        PlanInternet cargado = adapter.buscarPorId(planEjemplo.id()).orElseThrow();
        cargado.descontinuar();
        adapter.guardar(cargado);

        PlanInternet recargado = adapter.buscarPorId(planEjemplo.id()).orElseThrow();
        assertThat(recargado.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
    }

    @Test
    @DisplayName("Actualiza precio y velocidad")
    void actualizaPrecioYVelocidad() {
        adapter.guardar(planEjemplo);

        PlanInternet cargado = adapter.buscarPorId(planEjemplo.id()).orElseThrow();
        cargado.cambiarPrecio(Dinero.de(95000));
        cargado.cambiarVelocidad(VelocidadInternet.de(200, 40));
        adapter.guardar(cargado);

        PlanInternet recargado = adapter.buscarPorId(planEjemplo.id()).orElseThrow();
        assertThat(recargado.precioMensual()).isEqualTo(Dinero.de(95000));
        assertThat(recargado.velocidad().bajadaMbps()).isEqualTo(200);
    }

    @Test
    @DisplayName("Verifica existencia por id")
    void verificaExistencia() {
        adapter.guardar(planEjemplo);

        assertThat(adapter.existeConId(planEjemplo.id())).isTrue();
        assertThat(adapter.existeConId(java.util.UUID.randomUUID())).isFalse();
    }
}