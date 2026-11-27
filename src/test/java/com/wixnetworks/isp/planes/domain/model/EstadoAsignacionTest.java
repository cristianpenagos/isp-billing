package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EstadoAsignacionTest {

    @Nested
    @DisplayName("Transiciones validas")
    class TransicionesValidas {

        @Test
        @DisplayName("ACTIVA puede pasar a CANCELADA")
        void activaACancelada() {
            assertThatCode(() ->
                    EstadoAsignacion.ACTIVA.validarTransicionA(EstadoAsignacion.CANCELADA))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Transiciones invalidas")
    class TransicionesInvalidas {

        @Test
        @DisplayName("CANCELADA es terminal, no permite transicionar")
        void canceladaEsTerminal() {
            assertThatThrownBy(() ->
                    EstadoAsignacion.CANCELADA.validarTransicionA(EstadoAsignacion.ACTIVA))
                    .isInstanceOf(ConflictoEstadoException.class)
                    .hasMessageContaining("CANCELADA");
        }

        @Test
        @DisplayName("ACTIVA no puede transicionar a ACTIVA")
        void activaAActivaRechaza() {
            assertThatThrownBy(() ->
                    EstadoAsignacion.ACTIVA.validarTransicionA(EstadoAsignacion.ACTIVA))
                    .isInstanceOf(ConflictoEstadoException.class);
        }

        @Test
        @DisplayName("CANCELADA no puede transicionar a CANCELADA")
        void canceladaACanceladaRechaza() {
            assertThatThrownBy(() ->
                    EstadoAsignacion.CANCELADA.validarTransicionA(EstadoAsignacion.CANCELADA))
                    .isInstanceOf(ConflictoEstadoException.class);
        }
    }

    @Nested
    @DisplayName("Metodos de consulta")
    class MetodosConsulta {

        @Test
        @DisplayName("estaActiva responde correctamente")
        void estaActiva() {
            assertThat(EstadoAsignacion.ACTIVA.estaActiva()).isTrue();
            assertThat(EstadoAsignacion.CANCELADA.estaActiva()).isFalse();
        }

        @Test
        @DisplayName("estaCancelada responde correctamente")
        void estaCancelada() {
            assertThat(EstadoAsignacion.ACTIVA.estaCancelada()).isFalse();
            assertThat(EstadoAsignacion.CANCELADA.estaCancelada()).isTrue();
        }
    }
}