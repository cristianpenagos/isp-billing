package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanTVTest {

    private PlanTV planEjemplo() {
        return PlanTV.crear(
                "TV Premium",
                "Plan completo con canales deportivos",
                Dinero.de(55000),
                150,
                true,
                "Claro TV",
                3
        );
    }

    @Nested
    @DisplayName("Creacion valida")
    class CreacionValida {

        @Test
        @DisplayName("Crea plan con todos los datos validos")
        void creaValido() {
            PlanTV plan = planEjemplo();

            assertThat(plan.id()).isNotNull();
            assertThat(plan.nombre()).isEqualTo("TV Premium");
            assertThat(plan.cantidadCanales()).isEqualTo(150);
            assertThat(plan.incluyeHD()).isTrue();
            assertThat(plan.proveedor()).isEqualTo("Claro TV");
            assertThat(plan.dispositivosSimultaneos()).isEqualTo(3);
            assertThat(plan.estado()).isEqualTo(EstadoPlan.ACTIVO);
            assertThat(plan.fechaCreacion()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("Crea plan SD valido")
        void creaSD() {
            PlanTV plan = PlanTV.crear(
                    "TV Basico", null, Dinero.de(30000), 60, false, "DIRECTV", 1
            );

            assertThat(plan.incluyeHD()).isFalse();
            assertThat(plan.descripcion()).isEmpty();
        }

        @Test
        @DisplayName("Trim al nombre, descripcion y proveedor")
        void aplicaTrim() {
            PlanTV plan = PlanTV.crear(
                    "  TV Plus  ",
                    "  Descripcion  ",
                    Dinero.de(45000),
                    100, true,
                    "  Movistar TV  ",
                    2
            );

            assertThat(plan.nombre()).isEqualTo("TV Plus");
            assertThat(plan.proveedor()).isEqualTo("Movistar TV");
        }

        @Test
        @DisplayName("Cada plan nuevo tiene UUID distinto")
        void generaUuidsDistintos() {
            PlanTV a = planEjemplo();
            PlanTV b = planEjemplo();

            assertThat(a.id()).isNotEqualTo(b.id());
        }

        @Test
        @DisplayName("Acepta valores en los limites")
        void aceptaLimites() {
            PlanTV plan = PlanTV.crear(
                    "Min", null, Dinero.de(1), 1, false, "AB", 1
            );

            assertThat(plan.cantidadCanales()).isEqualTo(1);
            assertThat(plan.dispositivosSimultaneos()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Validaciones de registro")
    class ValidacionesRegistro {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "   "})
        @DisplayName("Rechaza nombre null o vacio")
        void rechazaNombreVacio(String nombre) {
            assertThatThrownBy(() -> PlanTV.crear(
                    nombre, null, Dinero.de(55000), 150, true, "Claro TV", 3))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100})
        @DisplayName("Rechaza canales cero o negativos")
        void rechazaCanalesNoPositivos(int canales) {
            assertThatThrownBy(() -> PlanTV.crear(
                    "TV Plan", null, Dinero.de(55000), canales, true, "Claro TV", 3))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("canales");
        }

        @Test
        @DisplayName("Rechaza canales mayores al maximo")
        void rechazaCanalesDemasiadoAltos() {
            assertThatThrownBy(() -> PlanTV.crear(
                    "TV Plan", null, Dinero.de(55000), 501, true, "Claro TV", 3))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "X"})
        @DisplayName("Rechaza proveedor invalido")
        void rechazaProveedorInvalido(String proveedor) {
            assertThatThrownBy(() -> PlanTV.crear(
                    "TV Plan", null, Dinero.de(55000), 150, true, proveedor, 3))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, 11, 100})
        @DisplayName("Rechaza dispositivos fuera del rango 1-10")
        void rechazaDispositivosInvalidos(int dispositivos) {
            assertThatThrownBy(() -> PlanTV.crear(
                    "TV Plan", null, Dinero.de(55000), 150, true, "Claro TV", dispositivos))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Rechaza precio cero")
        void rechazaPrecioCero() {
            assertThatThrownBy(() -> PlanTV.crear(
                    "TV Plan", null, Dinero.cero(), 150, true, "Claro TV", 3))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("cero");
        }

        @Test
        @DisplayName("Rechaza precio null")
        void rechazaPrecioNull() {
            assertThatThrownBy(() -> PlanTV.crear(
                    "TV Plan", null, null, 150, true, "Claro TV", 3))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Reconstruccion desde persistencia")
    class Reconstruccion {

        @Test
        @DisplayName("Reconstruye respetando id, estado y fecha")
        void reconstruyeConDatosOriginales() {
            UUID id = UUID.randomUUID();
            LocalDate fecha = LocalDate.of(2026, 3, 15);

            PlanTV plan = PlanTV.reconstruir(
                    id, "TV Antiguo", null, Dinero.de(40000), 80, false,
                    "DIRECTV", 2, EstadoPlan.DESCONTINUADO, fecha
            );

            assertThat(plan.id()).isEqualTo(id);
            assertThat(plan.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
            assertThat(plan.fechaCreacion()).isEqualTo(fecha);
        }
    }

    @Nested
    @DisplayName("Transiciones de estado")
    class TransicionesEstado {

        @Test
        @DisplayName("Descontinuar plan ACTIVO")
        void descontinuar() {
            PlanTV plan = planEjemplo();
            plan.descontinuar();

            assertThat(plan.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
            assertThat(plan.puedeSerContratado()).isFalse();
        }

        @Test
        @DisplayName("Reactivar plan DESCONTINUADO")
        void reactivar() {
            PlanTV plan = planEjemplo();
            plan.descontinuar();
            plan.reactivar();

            assertThat(plan.estado()).isEqualTo(EstadoPlan.ACTIVO);
        }

        @Test
        @DisplayName("Rechaza transiciones repetidas")
        void rechazaTransicionesRepetidas() {
            PlanTV plan = planEjemplo();

            assertThatThrownBy(plan::reactivar)
                    .isInstanceOf(ConflictoEstadoException.class);
        }
    }

    @Nested
    @DisplayName("Cambios de datos")
    class CambiosDatos {

        @Test
        @DisplayName("Cambia nombre")
        void cambiaNombre() {
            PlanTV plan = planEjemplo();
            plan.cambiarNombre("TV Premium Plus");

            assertThat(plan.nombre()).isEqualTo("TV Premium Plus");
        }

        @Test
        @DisplayName("Cambia precio")
        void cambiaPrecio() {
            PlanTV plan = planEjemplo();
            plan.cambiarPrecio(Dinero.de(65000));

            assertThat(plan.precioMensual()).isEqualTo(Dinero.de(65000));
        }

        @Test
        @DisplayName("Cambia cantidad de canales")
        void cambiaCanales() {
            PlanTV plan = planEjemplo();
            plan.cambiarCantidadCanales(200);

            assertThat(plan.cantidadCanales()).isEqualTo(200);
        }

        @Test
        @DisplayName("Cambia a SD y de vuelta a HD")
        void cambiaHD() {
            PlanTV plan = planEjemplo();
            plan.cambiarIncluyeHD(false);

            assertThat(plan.incluyeHD()).isFalse();

            plan.cambiarIncluyeHD(true);
            assertThat(plan.incluyeHD()).isTrue();
        }

        @Test
        @DisplayName("Cambia proveedor")
        void cambiaProveedor() {
            PlanTV plan = planEjemplo();
            plan.cambiarProveedor("DIRECTV");

            assertThat(plan.proveedor()).isEqualTo("DIRECTV");
        }

        @Test
        @DisplayName("Cambia dispositivos simultaneos")
        void cambiaDispositivos() {
            PlanTV plan = planEjemplo();
            plan.cambiarDispositivosSimultaneos(5);

            assertThat(plan.dispositivosSimultaneos()).isEqualTo(5);
        }

        @Test
        @DisplayName("Rechaza cambio a canales invalidos")
        void rechazaCambioCanalesInvalidos() {
            PlanTV plan = planEjemplo();

            assertThatThrownBy(() -> plan.cambiarCantidadCanales(0))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Permite cambios aun si esta DESCONTINUADO")
        void permiteCambiosDescontinuado() {
            PlanTV plan = planEjemplo();
            plan.descontinuar();

            assertThatCode(() -> {
                plan.cambiarPrecio(Dinero.de(70000));
                plan.cambiarCantidadCanales(200);
                plan.cambiarProveedor("Movistar TV");
            }).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Igualdad por identidad (UUID)")
    class IgualdadIdentidad {

        @Test
        @DisplayName("Dos planes con mismo UUID son iguales")
        void mismoIdSonIguales() {
            UUID id = UUID.randomUUID();
            LocalDate hoy = LocalDate.now();

            PlanTV a = PlanTV.reconstruir(
                    id, "TV A", null, Dinero.de(55000), 150, true, "Claro", 3,
                    EstadoPlan.ACTIVO, hoy);
            PlanTV b = PlanTV.reconstruir(
                    id, "TV B", null, Dinero.de(99000), 200, false, "DIRECTV", 5,
                    EstadoPlan.DESCONTINUADO, hoy);

            assertThat(a).isEqualTo(b);
        }

        @Test
        @DisplayName("Distinto UUID no son iguales")
        void distintoIdNoSonIguales() {
            PlanTV a = planEjemplo();
            PlanTV b = planEjemplo();

            assertThat(a).isNotEqualTo(b);
        }
    }
}