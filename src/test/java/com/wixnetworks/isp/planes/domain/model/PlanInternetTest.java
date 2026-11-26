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

class PlanInternetTest {

    private PlanInternet planEjemplo() {
        return PlanInternet.crear(
                "Hogar 100 megas",
                "Plan residencial estandar",
                Dinero.de(87900),
                VelocidadInternet.de(100, 20)
        );
    }

    @Nested
    @DisplayName("Creacion de plan nuevo")
    class CreacionNueva {

        @Test
        @DisplayName("Crea plan con todos los datos validos")
        void creaValido() {
            PlanInternet plan = planEjemplo();

            assertThat(plan.id()).isNotNull();
            assertThat(plan.nombre()).isEqualTo("Hogar 100 megas");
            assertThat(plan.descripcion()).contains("Plan residencial estandar");
            assertThat(plan.precioMensual()).isEqualTo(Dinero.de(87900));
            assertThat(plan.velocidad()).isEqualTo(VelocidadInternet.de(100, 20));
            assertThat(plan.estado()).isEqualTo(EstadoPlan.ACTIVO);
            assertThat(plan.fechaCreacion()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("Permite crear sin descripcion")
        void creaSinDescripcion() {
            PlanInternet plan = PlanInternet.crear(
                    "Basico 20",
                    null,
                    Dinero.de(45000),
                    VelocidadInternet.de(20, 5)
            );

            assertThat(plan.descripcion()).isEmpty();
        }

        @Test
        @DisplayName("Trim al nombre y descripcion")
        void aplicaTrim() {
            PlanInternet plan = PlanInternet.crear(
                    "   Hogar Plus   ",
                    "   Descripcion con espacios   ",
                    Dinero.de(100000),
                    VelocidadInternet.simetrica(200)
            );

            assertThat(plan.nombre()).isEqualTo("Hogar Plus");
            assertThat(plan.descripcion()).contains("Descripcion con espacios");
        }

        @Test
        @DisplayName("Descripcion vacia o solo espacios se guarda como null")
        void descripcionVaciaEsNull() {
            PlanInternet plan = PlanInternet.crear(
                    "Basico",
                    "   ",
                    Dinero.de(45000),
                    VelocidadInternet.de(20, 5)
            );

            assertThat(plan.descripcion()).isEmpty();
        }

        @Test
        @DisplayName("Cada plan nuevo tiene UUID distinto")
        void generaUuidsDistintos() {
            PlanInternet a = planEjemplo();
            PlanInternet b = planEjemplo();

            assertThat(a.id()).isNotEqualTo(b.id());
        }

        @Test
        @DisplayName("Plan nuevo siempre inicia en ACTIVO")
        void iniciaActivo() {
            PlanInternet plan = planEjemplo();
            assertThat(plan.estado()).isEqualTo(EstadoPlan.ACTIVO);
            assertThat(plan.puedeSerContratado()).isTrue();
        }
    }

    @Nested
    @DisplayName("Validaciones de registro")
    class ValidacionesRegistro {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "   ", "\t"})
        @DisplayName("Rechaza nombre null, vacio o solo espacios")
        void rechazaNombreVacio(String nombreInvalido) {
            assertThatThrownBy(() -> PlanInternet.crear(
                    nombreInvalido, null, Dinero.de(87900), VelocidadInternet.de(100, 20)))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("nombre");
        }

        @ParameterizedTest
        @ValueSource(strings = {"ab", "a", "x"})
        @DisplayName("Rechaza nombre con menos de 3 caracteres")
        void rechazaNombreMuyCorto(String nombreCorto) {
            assertThatThrownBy(() -> PlanInternet.crear(
                    nombreCorto, null, Dinero.de(87900), VelocidadInternet.de(100, 20)))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("3");
        }

        @Test
        @DisplayName("Rechaza nombre con mas de 100 caracteres")
        void rechazaNombreMuyLargo() {
            String nombreLargo = "a".repeat(101);
            assertThatThrownBy(() -> PlanInternet.crear(
                    nombreLargo, null, Dinero.de(87900), VelocidadInternet.de(100, 20)))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("100");
        }

        @Test
        @DisplayName("Rechaza descripcion con mas de 500 caracteres")
        void rechazaDescripcionMuyLarga() {
            String descLarga = "a".repeat(501);
            assertThatThrownBy(() -> PlanInternet.crear(
                    "Plan", descLarga, Dinero.de(87900), VelocidadInternet.de(100, 20)))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("500");
        }

        @Test
        @DisplayName("Rechaza precio null")
        void rechazaPrecioNull() {
            assertThatThrownBy(() -> PlanInternet.crear(
                    "Plan", null, null, VelocidadInternet.de(100, 20)))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza precio cero")
        void rechazaPrecioCero() {
            assertThatThrownBy(() -> PlanInternet.crear(
                    "Plan", null, Dinero.cero(), VelocidadInternet.de(100, 20)))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("cero");
        }

        @Test
        @DisplayName("Rechaza velocidad null")
        void rechazaVelocidadNull() {
            assertThatThrownBy(() -> PlanInternet.crear(
                    "Plan", null, Dinero.de(87900), null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Reconstruccion desde persistencia")
    class Reconstruccion {

        @Test
        @DisplayName("Reconstruye respetando id, estado y fecha originales")
        void reconstruyeConDatosOriginales() {
            UUID id = UUID.randomUUID();
            LocalDate fecha = LocalDate.of(2026, 1, 15);

            PlanInternet plan = PlanInternet.reconstruir(
                    id, "Hogar 100", "desc", Dinero.de(87900),
                    VelocidadInternet.de(100, 20), EstadoPlan.DESCONTINUADO, fecha
            );

            assertThat(plan.id()).isEqualTo(id);
            assertThat(plan.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
            assertThat(plan.fechaCreacion()).isEqualTo(fecha);
        }

        @Test
        @DisplayName("Rechaza reconstruccion con id null")
        void rechazaIdNull() {
            assertThatThrownBy(() -> PlanInternet.reconstruir(
                    null, "Plan", null, Dinero.de(87900),
                    VelocidadInternet.de(100, 20), EstadoPlan.ACTIVO, LocalDate.now()))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza reconstruccion con estado null")
        void rechazaEstadoNull() {
            assertThatThrownBy(() -> PlanInternet.reconstruir(
                    UUID.randomUUID(), "Plan", null, Dinero.de(87900),
                    VelocidadInternet.de(100, 20), null, LocalDate.now()))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Transiciones de estado")
    class TransicionesEstado {

        @Test
        @DisplayName("Descontinuar plan ACTIVO")
        void descontinuar() {
            PlanInternet plan = planEjemplo();

            plan.descontinuar();

            assertThat(plan.estado()).isEqualTo(EstadoPlan.DESCONTINUADO);
            assertThat(plan.puedeSerContratado()).isFalse();
        }

        @Test
        @DisplayName("Reactivar plan DESCONTINUADO")
        void reactivar() {
            PlanInternet plan = planEjemplo();
            plan.descontinuar();

            plan.reactivar();

            assertThat(plan.estado()).isEqualTo(EstadoPlan.ACTIVO);
            assertThat(plan.puedeSerContratado()).isTrue();
        }

        @Test
        @DisplayName("Rechaza descontinuar plan ya DESCONTINUADO")
        void rechazaDescontinuarDescontinuado() {
            PlanInternet plan = planEjemplo();
            plan.descontinuar();

            assertThatThrownBy(plan::descontinuar)
                    .isInstanceOf(ConflictoEstadoException.class);
        }

        @Test
        @DisplayName("Rechaza reactivar plan ya ACTIVO")
        void rechazaReactivarActivo() {
            PlanInternet plan = planEjemplo();

            assertThatThrownBy(plan::reactivar)
                    .isInstanceOf(ConflictoEstadoException.class);
        }
    }

    @Nested
    @DisplayName("Cambios de datos")
    class CambiosDatos {

        @Test
        @DisplayName("Cambia nombre con valor valido")
        void cambiaNombre() {
            PlanInternet plan = planEjemplo();
            plan.cambiarNombre("Hogar 100 megas Plus");

            assertThat(plan.nombre()).isEqualTo("Hogar 100 megas Plus");
        }

        @Test
        @DisplayName("Rechaza cambio a nombre invalido")
        void rechazaNombreInvalido() {
            PlanInternet plan = planEjemplo();

            assertThatThrownBy(() -> plan.cambiarNombre(""))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Cambia descripcion")
        void cambiaDescripcion() {
            PlanInternet plan = planEjemplo();
            plan.cambiarDescripcion("Nueva descripcion actualizada");

            assertThat(plan.descripcion()).contains("Nueva descripcion actualizada");
        }

        @Test
        @DisplayName("Puede dejar descripcion en null")
        void limpiaDescripcion() {
            PlanInternet plan = planEjemplo();
            plan.cambiarDescripcion(null);

            assertThat(plan.descripcion()).isEmpty();
        }

        @Test
        @DisplayName("Cambia precio con nuevo valor")
        void cambiaPrecio() {
            PlanInternet plan = planEjemplo();
            Dinero nuevoPrecio = Dinero.de(95000);

            plan.cambiarPrecio(nuevoPrecio);

            assertThat(plan.precioMensual()).isEqualTo(nuevoPrecio);
        }

        @Test
        @DisplayName("Rechaza cambio a precio null")
        void rechazaPrecioNull() {
            PlanInternet plan = planEjemplo();
            assertThatThrownBy(() -> plan.cambiarPrecio(null))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Rechaza cambio a precio cero")
        void rechazaPrecioCero() {
            PlanInternet plan = planEjemplo();
            assertThatThrownBy(() -> plan.cambiarPrecio(Dinero.cero()))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Cambia velocidad")
        void cambiaVelocidad() {
            PlanInternet plan = planEjemplo();
            VelocidadInternet nueva = VelocidadInternet.de(300, 50);

            plan.cambiarVelocidad(nueva);

            assertThat(plan.velocidad()).isEqualTo(nueva);
        }

        @Test
        @DisplayName("Permite cambios aun si esta DESCONTINUADO")
        void permiteCambiosDescontinuado() {
            PlanInternet plan = planEjemplo();
            plan.descontinuar();

            assertThatCode(() -> {
                plan.cambiarPrecio(Dinero.de(95000));
                plan.cambiarVelocidad(VelocidadInternet.de(200, 40));
                plan.cambiarNombre("Hogar 200 renovado");
            }).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Igualdad por identidad (UUID)")
    class IgualdadIdentidad {

        @Test
        @DisplayName("Dos planes con mismo UUID son iguales (aun con datos distintos)")
        void mismoIdSonIguales() {
            UUID id = UUID.randomUUID();
            LocalDate hoy = LocalDate.now();

            PlanInternet a = PlanInternet.reconstruir(
                    id, "Plan A", null, Dinero.de(87900),
                    VelocidadInternet.de(100, 20), EstadoPlan.ACTIVO, hoy);

            PlanInternet b = PlanInternet.reconstruir(
                    id, "Plan B con otro nombre", "otra desc",
                    Dinero.de(50000), VelocidadInternet.simetrica(200),
                    EstadoPlan.DESCONTINUADO, hoy);

            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        @DisplayName("Dos planes con mismos datos pero distinto UUID no son iguales")
        void distintoIdNoSonIguales() {
            PlanInternet a = planEjemplo();
            PlanInternet b = planEjemplo();

            assertThat(a).isNotEqualTo(b);
        }
    }
}
