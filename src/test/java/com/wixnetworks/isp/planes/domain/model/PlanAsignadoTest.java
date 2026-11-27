package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanAsignadoTest {

    private final UUID CLIENTE_ID = UUID.randomUUID();
    private final UUID PLAN_ID = UUID.randomUUID();
    private final Dinero PRECIO = Dinero.de(87900);

    private PlanAsignado asignacionEjemplo() {
        return PlanAsignado.crear(
                CLIENTE_ID,
                TipoServicio.INTERNET,
                PLAN_ID,
                PRECIO,
                LocalDate.of(2026, 12, 1)
        );
    }

    @Nested
    @DisplayName("Creacion valida")
    class CreacionValida {

        @Test
        @DisplayName("Crea asignacion con todos los datos validos")
        void creaValida() {
            PlanAsignado a = asignacionEjemplo();

            assertThat(a.id()).isNotNull();
            assertThat(a.clienteId()).isEqualTo(CLIENTE_ID);
            assertThat(a.tipoServicio()).isEqualTo(TipoServicio.INTERNET);
            assertThat(a.planId()).isEqualTo(PLAN_ID);
            assertThat(a.precioCongelado()).isEqualTo(PRECIO);
            assertThat(a.fechaInicio()).isEqualTo(LocalDate.of(2026, 12, 1));
            assertThat(a.estado()).isEqualTo(EstadoAsignacion.ACTIVA);
            assertThat(a.fechaCancelacion()).isEmpty();
            assertThat(a.fechaRegistro()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("Crea asignacion para TV")
        void creaParaTV() {
            PlanAsignado a = PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.TV, PLAN_ID,
                    Dinero.de(55000), LocalDate.now()
            );

            assertThat(a.tipoServicio()).isEqualTo(TipoServicio.TV);
            assertThat(a.tipoServicio().esTV()).isTrue();
        }

        @Test
        @DisplayName("Cada asignacion tiene UUID propio distinto")
        void generaUuidsDistintos() {
            PlanAsignado a = asignacionEjemplo();
            PlanAsignado b = asignacionEjemplo();

            assertThat(a.id()).isNotEqualTo(b.id());
        }

        @Test
        @DisplayName("Permite fechaInicio en el pasado reciente")
        void permitePasadoReciente() {
            LocalDate hace6meses = LocalDate.now().minusMonths(6);
            PlanAsignado a = PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO, hace6meses
            );

            assertThat(a.fechaInicio()).isEqualTo(hace6meses);
        }

        @Test
        @DisplayName("Permite fechaInicio en el futuro")
        void permiteFuturo() {
            LocalDate enUnMes = LocalDate.now().plusMonths(1);
            PlanAsignado a = PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO, enUnMes
            );

            assertThat(a.fechaInicio()).isEqualTo(enUnMes);
        }
    }

    @Nested
    @DisplayName("Validaciones de creacion")
    class ValidacionesCreacion {

        @Test
        @DisplayName("Rechaza clienteId null")
        void rechazaClienteIdNull() {
            assertThatThrownBy(() -> PlanAsignado.crear(
                    null, TipoServicio.INTERNET, PLAN_ID, PRECIO, LocalDate.now()))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza tipoServicio null")
        void rechazaTipoServicioNull() {
            assertThatThrownBy(() -> PlanAsignado.crear(
                    CLIENTE_ID, null, PLAN_ID, PRECIO, LocalDate.now()))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza planId null")
        void rechazaPlanIdNull() {
            assertThatThrownBy(() -> PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, null, PRECIO, LocalDate.now()))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza precio null")
        void rechazaPrecioNull() {
            assertThatThrownBy(() -> PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, null, LocalDate.now()))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza precio cero")
        void rechazaPrecioCero() {
            assertThatThrownBy(() -> PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID,
                    Dinero.cero(), LocalDate.now()))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Rechaza fechaInicio null")
        void rechazaFechaInicioNull() {
            assertThatThrownBy(() -> PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO, null))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza fechaInicio demasiado antigua (>10 anos)")
        void rechazaFechaMuyAntigua() {
            LocalDate hace15Anos = LocalDate.now().minusYears(15);
            assertThatThrownBy(() -> PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO, hace15Anos))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("10");
        }
    }

    @Nested
    @DisplayName("Cancelacion")
    class Cancelacion {

        @Test
        @DisplayName("Cancelar marca estado y fecha")
        void cancelar() {
            PlanAsignado a = asignacionEjemplo();

            a.cancelar();

            assertThat(a.estado()).isEqualTo(EstadoAsignacion.CANCELADA);
            assertThat(a.fechaCancelacion()).contains(LocalDate.now());
            assertThat(a.estaCancelada()).isTrue();
            assertThat(a.estaActiva()).isFalse();
        }

        @Test
        @DisplayName("No se puede cancelar dos veces (es terminal)")
        void noSePuedeCancelarDosVeces() {
            PlanAsignado a = asignacionEjemplo();
            a.cancelar();

            assertThatThrownBy(a::cancelar)
                    .isInstanceOf(ConflictoEstadoException.class);
        }
    }

    @Nested
    @DisplayName("Reconstruccion desde persistencia")
    class Reconstruccion {

        @Test
        @DisplayName("Reconstruye asignacion ACTIVA respetando datos")
        void reconstruyeActiva() {
            UUID id = UUID.randomUUID();
            LocalDate inicio = LocalDate.of(2026, 3, 1);
            LocalDate registro = LocalDate.of(2026, 2, 28);

            PlanAsignado a = PlanAsignado.reconstruir(
                    id, CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    inicio, EstadoAsignacion.ACTIVA, null, registro
            );

            assertThat(a.id()).isEqualTo(id);
            assertThat(a.fechaCancelacion()).isEmpty();
        }

        @Test
        @DisplayName("Reconstruye asignacion CANCELADA con fechaCancelacion")
        void reconstruyeCancelada() {
            LocalDate inicio = LocalDate.of(2026, 3, 1);
            LocalDate cancel = LocalDate.of(2026, 8, 15);

            PlanAsignado a = PlanAsignado.reconstruir(
                    UUID.randomUUID(), CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    inicio, EstadoAsignacion.CANCELADA, cancel, inicio
            );

            assertThat(a.estaCancelada()).isTrue();
            assertThat(a.fechaCancelacion()).contains(cancel);
        }

        @Test
        @DisplayName("Rechaza reconstruccion CANCELADA sin fechaCancelacion")
        void rechazaCanceladaSinFecha() {
            assertThatThrownBy(() -> PlanAsignado.reconstruir(
                    UUID.randomUUID(), CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    LocalDate.now(), EstadoAsignacion.CANCELADA, null, LocalDate.now()))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Rechaza reconstruccion ACTIVA con fechaCancelacion")
        void rechazaActivaConFechaCancelacion() {
            assertThatThrownBy(() -> PlanAsignado.reconstruir(
                    UUID.randomUUID(), CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    LocalDate.now(), EstadoAsignacion.ACTIVA, LocalDate.now(), LocalDate.now()))
                    .isInstanceOf(DatoInvalidoException.class);
        }
    }

    @Nested
    @DisplayName("Regla de facturacion (debeIncluirseEnFacturaDe)")
    class ReglaFacturacion {

        @Test
        @DisplayName("Asignacion ACTIVA ya iniciada debe incluirse")
        void activaYaIniciadaSi() {
            PlanAsignado a = PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    LocalDate.of(2026, 1, 1)
            );

            assertThat(a.debeIncluirseEnFacturaDe(LocalDate.of(2026, 6, 15))).isTrue();
        }

        @Test
        @DisplayName("Asignacion ACTIVA aun no iniciada NO debe incluirse")
        void activaFuturaNo() {
            PlanAsignado a = PlanAsignado.crear(
                    CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    LocalDate.of(2027, 3, 1)
            );

            assertThat(a.debeIncluirseEnFacturaDe(LocalDate.of(2026, 12, 15))).isFalse();
        }

        @Test
        @DisplayName("Cancelada despues del mes consultado SI se incluye")
        void canceladaDespuesSi() {
            PlanAsignado a = PlanAsignado.reconstruir(
                    UUID.randomUUID(), CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    LocalDate.of(2026, 1, 1),
                    EstadoAsignacion.CANCELADA,
                    LocalDate.of(2026, 8, 15),  // cancelado en agosto
                    LocalDate.of(2026, 1, 1)
            );

            // Factura de julio: cancelacion fue DESPUES, incluir
            assertThat(a.debeIncluirseEnFacturaDe(LocalDate.of(2026, 7, 15))).isTrue();
        }

        @Test
        @DisplayName("Cancelada antes del mes consultado NO se incluye")
        void canceladaAntesNo() {
            PlanAsignado a = PlanAsignado.reconstruir(
                    UUID.randomUUID(), CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    LocalDate.of(2026, 1, 1),
                    EstadoAsignacion.CANCELADA,
                    LocalDate.of(2026, 6, 15),  // cancelado en junio
                    LocalDate.of(2026, 1, 1)
            );

            // Factura de agosto: cancelacion fue antes, NO incluir
            assertThat(a.debeIncluirseEnFacturaDe(LocalDate.of(2026, 8, 15))).isFalse();
        }

        @Test
        @DisplayName("Rechaza consulta con fecha null")
        void rechazaConsultaNull() {
            PlanAsignado a = asignacionEjemplo();
            assertThatThrownBy(() -> a.debeIncluirseEnFacturaDe(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Inmutabilidad del precio congelado")
    class InmutabilidadPrecio {

        @Test
        @DisplayName("No existe metodo cambiarPrecio en el aggregate")
        void noHayMetodoCambiarPrecio() {
            // Validamos por diseno: inspeccionamos los metodos publicos
            PlanAsignado a = asignacionEjemplo();

            boolean tieneCambiarPrecio = java.util.Arrays.stream(
                            a.getClass().getDeclaredMethods())
                    .anyMatch(m -> m.getName().toLowerCase().contains("cambiarprecio"));

            assertThat(tieneCambiarPrecio)
                    .as("PlanAsignado NO debe tener metodo cambiarPrecio - el precio congelado es inmutable")
                    .isFalse();
        }

        @Test
        @DisplayName("El precio despues de cancelar sigue siendo el mismo")
        void precioInmutableTrasCancelacion() {
            PlanAsignado a = asignacionEjemplo();
            Dinero precioOriginal = a.precioCongelado();

            a.cancelar();

            assertThat(a.precioCongelado()).isEqualTo(precioOriginal);
        }
    }

    @Nested
    @DisplayName("Igualdad por identidad (UUID)")
    class IgualdadIdentidad {

        @Test
        @DisplayName("Dos asignaciones con mismo UUID son iguales")
        void mismoIdSonIguales() {
            UUID id = UUID.randomUUID();
            LocalDate hoy = LocalDate.now();

            PlanAsignado a = PlanAsignado.reconstruir(
                    id, CLIENTE_ID, TipoServicio.INTERNET, PLAN_ID, PRECIO,
                    hoy, EstadoAsignacion.ACTIVA, null, hoy);
            PlanAsignado b = PlanAsignado.reconstruir(
                    id, UUID.randomUUID(), TipoServicio.TV, UUID.randomUUID(),
                    Dinero.de(99000), hoy.minusMonths(1),
                    EstadoAsignacion.CANCELADA, hoy, hoy);

            assertThat(a).isEqualTo(b);
        }

        @Test
        @DisplayName("Dos asignaciones con mismos datos pero distinto UUID no son iguales")
        void distintoIdNoSonIguales() {
            PlanAsignado a = asignacionEjemplo();
            PlanAsignado b = asignacionEjemplo();

            assertThat(a).isNotEqualTo(b);
        }
    }
}