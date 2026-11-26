package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VelocidadInternetTest {

    @Nested
    @DisplayName("Creacion valida")
    class CreacionValida {

        @Test
        @DisplayName("Crea velocidad asimetrica 100/20")
        void creaAsimetrica() {
            VelocidadInternet vel = VelocidadInternet.de(100, 20);

            assertThat(vel.bajadaMbps()).isEqualTo(100);
            assertThat(vel.subidaMbps()).isEqualTo(20);
        }

        @Test
        @DisplayName("Crea velocidad simetrica 300/300")
        void creaSimetrica() {
            VelocidadInternet vel = VelocidadInternet.simetrica(300);

            assertThat(vel.bajadaMbps()).isEqualTo(300);
            assertThat(vel.subidaMbps()).isEqualTo(300);
            assertThat(vel.esSimetrica()).isTrue();
        }

        @Test
        @DisplayName("Acepta velocidades minimas de 1 Mbps")
        void aceptaMinimo() {
            VelocidadInternet vel = VelocidadInternet.de(1, 1);
            assertThat(vel.bajadaMbps()).isEqualTo(1);
        }

        @Test
        @DisplayName("Acepta velocidades maximas de 10000 Mbps")
        void aceptaMaximo() {
            VelocidadInternet vel = VelocidadInternet.simetrica(10_000);
            assertThat(vel.bajadaMbps()).isEqualTo(10_000);
        }

        @Test
        @DisplayName("Permite bajada igual a subida (minimo caso simetrico)")
        void permiteBajadaIgualSubida() {
            VelocidadInternet vel = VelocidadInternet.de(50, 50);
            assertThat(vel.esSimetrica()).isTrue();
        }
    }

    @Nested
    @DisplayName("Rechazo de valores invalidos")
    class RechazoInvalidos {

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100, Integer.MIN_VALUE})
        @DisplayName("Rechaza bajada cero o negativa")
        void rechazaBajadaNoPositiva(int bajada) {
            assertThatThrownBy(() -> VelocidadInternet.de(bajada, 10))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("bajada");
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -50})
        @DisplayName("Rechaza subida cero o negativa")
        void rechazaSubidaNoPositiva(int subida) {
            assertThatThrownBy(() -> VelocidadInternet.de(100, subida))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("subida");
        }

        @Test
        @DisplayName("Rechaza bajada mayor al maximo permitido")
        void rechazaBajadaDemasiadoAlta() {
            assertThatThrownBy(() -> VelocidadInternet.de(10_001, 100))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("10000");
        }

        @Test
        @DisplayName("Rechaza subida mayor a la bajada (regla ISP residencial)")
        void rechazaSubidaMayorQueBajada() {
            assertThatThrownBy(() -> VelocidadInternet.de(100, 150))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("subida")
                    .hasMessageContaining("bajada");
        }

        @Test
        @DisplayName("Rechaza simetrica negativa o cero")
        void rechazaSimetricaInvalida() {
            assertThatThrownBy(() -> VelocidadInternet.simetrica(0))
                    .isInstanceOf(DatoInvalidoException.class);
            assertThatThrownBy(() -> VelocidadInternet.simetrica(-10))
                    .isInstanceOf(DatoInvalidoException.class);
        }
    }

    @Nested
    @DisplayName("Comparaciones")
    class Comparaciones {

        @Test
        @DisplayName("esMasRapidaQue compara por bajada")
        void esMasRapidaPorBajada() {
            VelocidadInternet lenta = VelocidadInternet.de(50, 10);
            VelocidadInternet rapida = VelocidadInternet.de(300, 50);

            assertThat(rapida.esMasRapidaQue(lenta)).isTrue();
            assertThat(lenta.esMasRapidaQue(rapida)).isFalse();
        }

        @Test
        @DisplayName("Dos velocidades iguales no son mas rapidas una que otra")
        void igualesNoSonMasRapidas() {
            VelocidadInternet a = VelocidadInternet.de(100, 20);
            VelocidadInternet b = VelocidadInternet.de(100, 20);

            assertThat(a.esMasRapidaQue(b)).isFalse();
            assertThat(b.esMasRapidaQue(a)).isFalse();
        }

        @Test
        @DisplayName("esSimetrica detecta planes simetricos")
        void detectaSimetrica() {
            assertThat(VelocidadInternet.simetrica(300).esSimetrica()).isTrue();
            assertThat(VelocidadInternet.de(100, 20).esSimetrica()).isFalse();
        }
    }

    @Nested
    @DisplayName("Formatos de salida")
    class FormatosSalida {

        @Test
        @DisplayName("Formato legible con flechas unicode")
        void formatoLegible() {
            VelocidadInternet vel = VelocidadInternet.de(100, 20);
            assertThat(vel.formato()).isEqualTo("100 Mbps ↓ / 20 Mbps ↑");
        }

        @Test
        @DisplayName("Formato corto estilo listado")
        void formatoCorto() {
            VelocidadInternet vel = VelocidadInternet.de(100, 20);
            assertThat(vel.formatoCorto()).isEqualTo("100/20");
        }

        @Test
        @DisplayName("toString devuelve el formato legible")
        void toStringEsFormato() {
            VelocidadInternet vel = VelocidadInternet.de(100, 20);
            assertThat(vel.toString()).isEqualTo(vel.formato());
        }
    }

    @Nested
    @DisplayName("Igualdad por valor")
    class IgualdadValor {

        @Test
        @DisplayName("Dos velocidades con mismos valores son iguales")
        void mismosValoresSonIguales() {
            VelocidadInternet a = VelocidadInternet.de(100, 20);
            VelocidadInternet b = VelocidadInternet.de(100, 20);

            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        @DisplayName("Velocidades con bajada distinta no son iguales")
        void distintaBajadaNoIguales() {
            VelocidadInternet a = VelocidadInternet.de(100, 20);
            VelocidadInternet b = VelocidadInternet.de(200, 20);

            assertThat(a).isNotEqualTo(b);
        }

        @Test
        @DisplayName("Velocidades con subida distinta no son iguales")
        void distintaSubidaNoIguales() {
            VelocidadInternet a = VelocidadInternet.de(100, 20);
            VelocidadInternet b = VelocidadInternet.de(100, 50);

            assertThat(a).isNotEqualTo(b);
        }

        @Test
        @DisplayName("simetrica(300) es igual a de(300, 300)")
        void factoryMethodsProducenMismoResultado() {
            VelocidadInternet desdeSimetrica = VelocidadInternet.simetrica(300);
            VelocidadInternet desdeAsimetrica = VelocidadInternet.de(300, 300);

            assertThat(desdeSimetrica).isEqualTo(desdeAsimetrica);
        }
    }
}