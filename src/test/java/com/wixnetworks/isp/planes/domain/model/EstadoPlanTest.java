package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EstadoPlanTest {

    @Nested
    @DisplayName("Transiciones validas")
    class TransicionesValidas {

        @Test
        @DisplayName("ACTIVO puede pasar a DESCONTINUADO")
        void activoADescontinuado() {
            assertThatCode(() ->
                    EstadoPlan.ACTIVO.validarTransicionA(EstadoPlan.DESCONTINUADO))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("DESCONTINUADO puede volver a ACTIVO")
        void descontinuadoAActivo() {
            assertThatCode(() ->
                    EstadoPlan.DESCONTINUADO.validarTransicionA(EstadoPlan.ACTIVO))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Transiciones invalidas")
    class TransicionesInvalidas {

        @Test
        @DisplayName("ACTIVO no puede transicionar a ACTIVO (mismo estado)")
        void activoAActivoRechaza() {
            assertThatThrownBy(() ->
                    EstadoPlan.ACTIVO.validarTransicionA(EstadoPlan.ACTIVO))
                    .isInstanceOf(ConflictoEstadoException.class)
                    .hasMessageContaining("ACTIVO");
        }

        @Test
        @DisplayName("DESCONTINUADO no puede transicionar a DESCONTINUADO (mismo estado)")
        void descontinuadoADescontinuadoRechaza() {
            assertThatThrownBy(() ->
                    EstadoPlan.DESCONTINUADO.validarTransicionA(EstadoPlan.DESCONTINUADO))
                    .isInstanceOf(ConflictoEstadoException.class)
                    .hasMessageContaining("DESCONTINUADO");
        }
    }

    @Nested
    @DisplayName("Metodos de consulta")
    class MetodosConsulta {

        @Test
        @DisplayName("esActivo responde correctamente")
        void esActivo() {
            assertThat(EstadoPlan.ACTIVO.esActivo()).isTrue();
            assertThat(EstadoPlan.DESCONTINUADO.esActivo()).isFalse();
        }

        @Test
        @DisplayName("estaDescontinuado responde correctamente")
        void estaDescontinuado() {
            assertThat(EstadoPlan.ACTIVO.estaDescontinuado()).isFalse();
            assertThat(EstadoPlan.DESCONTINUADO.estaDescontinuado()).isTrue();
        }

        @Test
        @DisplayName("puedeSerContratado solo para ACTIVO")
        void puedeSerContratado() {
            assertThat(EstadoPlan.ACTIVO.puedeSerContratado()).isTrue();
            assertThat(EstadoPlan.DESCONTINUADO.puedeSerContratado()).isFalse();
        }
    }
}