package com.wixnetworks.isp.shared.domain.valueobject;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Objects;

/**
 * Value Object para montos de dinero en pesos colombianos (COP).
 *
 * Decisiones de diseno:
 *  - Solo maneja COP (Colombia no usa decimales habitualmente)
 *  - Usa BigDecimal internamente por seguridad numerica (nunca float/double con dinero)
 *  - Siempre redondea a 0 decimales (COP no usa centavos)
 *  - Nunca puede ser negativo (no tiene sentido en este dominio)
 *  - Inmutable: operaciones aritmeticas devuelven nuevos Dinero, nunca mutan
 *
 * Ejemplos:
 *  - Dinero.de(87900) representa $87.900 COP
 *  - Dinero.cero() representa $0
 *  - precio.mas(otroPrecio) devuelve un NUEVO Dinero con la suma
 */
public final class Dinero {

    private static final BigDecimal CERO_VALOR = BigDecimal.ZERO.setScale(0);

    private final BigDecimal valor;

    private Dinero(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * Factory method principal. Acepta un long (entero grande) porque
     * es lo mas natural: Dinero.de(87900).
     */
    public static Dinero de(long valor) {
        if (valor < 0) {
            throw new DatoInvalidoException(
                    "El valor monetario no puede ser negativo, recibido: " + valor);
        }
        return new Dinero(BigDecimal.valueOf(valor));
    }

    /**
     * Factory method alternativo para BigDecimal.
     * Redondea a 0 decimales usando HALF_UP (redondeo tradicional).
     */
    public static Dinero de(BigDecimal valor) {
        if (valor == null) {
            throw new DatoInvalidoException("El valor monetario no puede ser null");
        }
        if (valor.signum() < 0) {
            throw new DatoInvalidoException(
                    "El valor monetario no puede ser negativo, recibido: " + valor);
        }
        return new Dinero(valor.setScale(0, RoundingMode.HALF_UP));
    }

    /**
     * Shortcut para Dinero.de(0).
     */
    public static Dinero cero() {
        return new Dinero(CERO_VALOR);
    }

    // ============================================================
    // Operaciones aritmeticas (devuelven NUEVOS Dinero, no mutan)
    // ============================================================

    public Dinero mas(Dinero otro) {
        Objects.requireNonNull(otro, "No se puede sumar con null");
        return new Dinero(this.valor.add(otro.valor));
    }

    public Dinero menos(Dinero otro) {
        Objects.requireNonNull(otro, "No se puede restar con null");
        BigDecimal resultado = this.valor.subtract(otro.valor);
        if (resultado.signum() < 0) {
            throw new DatoInvalidoException(
                    "La resta produjo un valor negativo: " + resultado);
        }
        return new Dinero(resultado);
    }

    public Dinero multiplicar(int cantidad) {
        if (cantidad < 0) {
            throw new DatoInvalidoException(
                    "No se puede multiplicar por un numero negativo: " + cantidad);
        }
        return new Dinero(this.valor.multiply(BigDecimal.valueOf(cantidad)));
    }

    // ============================================================
    // Consultas
    // ============================================================

    public boolean esCero() {
        return this.valor.signum() == 0;
    }

    public boolean esMayorQue(Dinero otro) {
        Objects.requireNonNull(otro, "No se puede comparar con null");
        return this.valor.compareTo(otro.valor) > 0;
    }

    public boolean esMenorQue(Dinero otro) {
        Objects.requireNonNull(otro, "No se puede comparar con null");
        return this.valor.compareTo(otro.valor) < 0;
    }

    public BigDecimal valor() {
        return valor;
    }

    /**
     * Formato colombiano: "$ 87.900" (punto como separador de miles).
     */
    public String formato() {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(new Locale("es", "CO"));
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("$ #,##0", simbolos);
        return formato.format(valor);
    }

    // ============================================================
    // Igualdad por valor (NO por referencia)
    // ============================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Dinero dinero)) return false;
        return valor.compareTo(dinero.valor) == 0;
    }

    @Override
    public int hashCode() {
        return valor.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return formato();
    }
}