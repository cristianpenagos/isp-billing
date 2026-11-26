package com.wixnetworks.isp.shared.domain.valueobject;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DineroTest {

    @Nested
    @DisplayName("Creacion valida")
    class CreacionValida {

        @Test
        @DisplayName("Crea Dinero desde un long positivo")
        void creaDesdeLongPositivo() {
            Dinero precio = Dinero.de(87900);
            assertThat(precio.valor()).isEqualByComparingTo(new BigDecimal("87900"));
        }

        @Test
        @DisplayName("Crea Dinero cero")
        void creaCero() {
            Dinero cero = Dinero.cero();
            assertThat(cero.esCero()).isTrue();
        }

        @Test
        @DisplayName("Crea Dinero desde BigDecimal y redondea decimales")
        void creaDesdeDecimalRedondea() {
            Dinero precio = Dinero.de(new BigDecimal("87900.49"));
            assertThat(precio.valor()).isEqualByComparingTo(new BigDecimal("87900"));
        }

        @Test
        @DisplayName("Crea Dinero desde BigDecimal y redondea hacia arriba con .5")
        void creaDesdeDecimalRedondeaHaciaArriba() {
            Dinero precio = Dinero.de(new BigDecimal("87900.50"));
            assertThat(precio.valor()).isEqualByComparingTo(new BigDecimal("87901"));
        }

        @Test
        @DisplayName("Crea Dinero con cero desde long")
        void creaConCero() {
            Dinero cero = Dinero.de(0);
            assertThat(cero.esCero()).isTrue();
        }
    }

    @Nested
    @DisplayName("Rechazo de valores invalidos")
    class RechazoInvalidos {

        @ParameterizedTest
        @ValueSource(longs = {-1, -100, -87900, Long.MIN_VALUE})
        @DisplayName("Rechaza valores negativos desde long")
        void rechazaLongNegativo(long valorNegativo) {
            assertThatThrownBy(() -> Dinero.de(valorNegativo))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("negativo");
        }

        @Test
        @DisplayName("Rechaza BigDecimal negativo")
        void rechazaBigDecimalNegativo() {
            assertThatThrownBy(() -> Dinero.de(new BigDecimal("-1")))
                    .isInstanceOf(DatoInvalidoException.class);
        }

        @Test
        @DisplayName("Rechaza BigDecimal null")
        void rechazaNull() {
            assertThatThrownBy(() -> Dinero.de((BigDecimal) null))
                    .isInstanceOf(DatoInvalidoException.class);
        }
    }

    @Nested
    @DisplayName("Suma")
    class Suma {

        @Test
        @DisplayName("Suma dos montos correctamente")
        void sumaDosMontos() {
            Dinero a = Dinero.de(50000);
            Dinero b = Dinero.de(37900);

            Dinero resultado = a.mas(b);

            assertThat(resultado).isEqualTo(Dinero.de(87900));
        }

        @Test
        @DisplayName("Suma con cero devuelve el mismo monto")
        void sumaConCero() {
            Dinero precio = Dinero.de(87900);
            Dinero resultado = precio.mas(Dinero.cero());

            assertThat(resultado).isEqualTo(precio);
        }

        @Test
        @DisplayName("No muta el original al sumar")
        void noMutaOriginal() {
            Dinero original = Dinero.de(50000);
            original.mas(Dinero.de(1000));

            assertThat(original).isEqualTo(Dinero.de(50000));
        }

        @Test
        @DisplayName("Rechaza suma con null")
        void rechazaSumaConNull() {
            assertThatThrownBy(() -> Dinero.de(100).mas(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Resta")
    class Resta {

        @Test
        @DisplayName("Resta dos montos correctamente")
        void restaDosMontos() {
            Dinero a = Dinero.de(87900);
            Dinero b = Dinero.de(37900);

            Dinero resultado = a.menos(b);

            assertThat(resultado).isEqualTo(Dinero.de(50000));
        }

        @Test
        @DisplayName("Resta igual resulta en cero")
        void restaIgualEsCero() {
            Dinero precio = Dinero.de(87900);
            assertThat(precio.menos(precio).esCero()).isTrue();
        }

        @Test
        @DisplayName("Rechaza resta que daria negativo")
        void rechazaRestaNegativa() {
            assertThatThrownBy(() -> Dinero.de(100).menos(Dinero.de(200)))
                    .isInstanceOf(DatoInvalidoException.class)
                    .hasMessageContaining("negativo");
        }
    }

    @Nested
    @DisplayName("Multiplicacion")
    class Multiplicacion {

        @Test
        @DisplayName("Multiplica por cantidad entera")
        void multiplicaPorEntero() {
            Dinero mensualidad = Dinero.de(87900);
            Dinero anual = mensualidad.multiplicar(12);

            assertThat(anual).isEqualTo(Dinero.de(1054800));
        }

        @Test
        @DisplayName("Multiplicar por cero da cero")
        void multiplicarPorCeroEsCero() {
            Dinero precio = Dinero.de(87900);
            assertThat(precio.multiplicar(0).esCero()).isTrue();
        }

        @Test
        @DisplayName("Multiplicar por uno devuelve el mismo")
        void multiplicarPorUno() {
            Dinero precio = Dinero.de(87900);
            assertThat(precio.multiplicar(1)).isEqualTo(precio);
        }

        @Test
        @DisplayName("Rechaza multiplicacion por cantidad negativa")
        void rechazaMultiplicacionNegativa() {
            assertThatThrownBy(() -> Dinero.de(100).multiplicar(-1))
                    .isInstanceOf(DatoInvalidoException.class);
        }
    }

    @Nested
    @DisplayName("Comparaciones")
    class Comparaciones {

        @Test
        @DisplayName("esMayorQue detecta correctamente")
        void esMayorQue() {
            Dinero mayor = Dinero.de(100000);
            Dinero menor = Dinero.de(50000);

            assertThat(mayor.esMayorQue(menor)).isTrue();
            assertThat(menor.esMayorQue(mayor)).isFalse();
        }

        @Test
        @DisplayName("esMenorQue detecta correctamente")
        void esMenorQue() {
            Dinero menor = Dinero.de(50000);
            Dinero mayor = Dinero.de(100000);

            assertThat(menor.esMenorQue(mayor)).isTrue();
            assertThat(mayor.esMenorQue(menor)).isFalse();
        }

        @Test
        @DisplayName("Dos Dinero iguales no son mayor ni menor")
        void igualesNoSonMayorNiMenor() {
            Dinero a = Dinero.de(87900);
            Dinero b = Dinero.de(87900);

            assertThat(a.esMayorQue(b)).isFalse();
            assertThat(a.esMenorQue(b)).isFalse();
        }
    }

    @Nested
    @DisplayName("Formato de salida")
    class FormatoSalida {

        @Test
        @DisplayName("Formatea con separador de miles colombiano")
        void formateaConPuntoSeparador() {
            Dinero precio = Dinero.de(87900);
            assertThat(precio.formato()).isEqualTo("$ 87.900");
        }

        @Test
        @DisplayName("Formatea montos grandes con multiples separadores")
        void formateaMontoGrande() {
            Dinero precio = Dinero.de(1054800);
            assertThat(precio.formato()).isEqualTo("$ 1.054.800");
        }

        @Test
        @DisplayName("Formatea cero correctamente")
        void formateaCero() {
            assertThat(Dinero.cero().formato()).isEqualTo("$ 0");
        }

        @Test
        @DisplayName("toString devuelve el formato")
        void toStringEsFormato() {
            Dinero precio = Dinero.de(87900);
            assertThat(precio.toString()).isEqualTo(precio.formato());
        }
    }

    @Nested
    @DisplayName("Igualdad por valor")
    class IgualdadValor {

        @Test
        @DisplayName("Dos Dinero con mismo valor son iguales")
        void dosDineroConMismoValor() {
            Dinero a = Dinero.de(87900);
            Dinero b = Dinero.de(87900);

            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        @DisplayName("Dinero desde long y desde BigDecimal son iguales si el valor es igual")
        void igualesDesdeDistintosFactory() {
            Dinero desdeLong = Dinero.de(87900);
            Dinero desdeDecimal = Dinero.de(new BigDecimal("87900"));

            assertThat(desdeLong).isEqualTo(desdeDecimal);
        }

        @Test
        @DisplayName("Dos Dinero con valores distintos no son iguales")
        void distintosNoSonIguales() {
            Dinero a = Dinero.de(87900);
            Dinero b = Dinero.de(50000);

            assertThat(a).isNotEqualTo(b);
        }
    }
}