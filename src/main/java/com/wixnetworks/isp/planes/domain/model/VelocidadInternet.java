package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;

import java.util.Objects;

/**
 * Value Object que representa las velocidades de un plan de internet.
 *
 * Agrupa bajada y subida porque son conceptos cohesivos:
 *  - Siempre van juntos
 *  - Tienen reglas entre si (subida no puede ser mayor que bajada)
 *  - Tienen formatos de salida comunes
 *
 * Decisiones de diseno:
 *  - Mbps como unidad fija (suficiente para WIX, nadie vende Gbps a hogares aun)
 *  - Ambas velocidades deben ser > 0
 *  - Bajada >= subida (reglas tipicas de ISP residencial)
 *  - Maximo razonable: 10 Gbps = 10000 Mbps (defensa contra valores absurdos)
 *  - Inmutable (como todo value object)
 *
 * Ejemplos:
 *  - VelocidadInternet.de(100, 20) para plan 100/20 Mbps
 *  - VelocidadInternet.simetrica(300) para plan 300/300 Mbps (fibra)
 */
public final class VelocidadInternet {

    private static final int MINIMO_MBPS = 1;
    private static final int MAXIMO_MBPS = 10_000;

    private final int bajadaMbps;
    private final int subidaMbps;

    private VelocidadInternet(int bajadaMbps, int subidaMbps) {
        this.bajadaMbps = bajadaMbps;
        this.subidaMbps = subidaMbps;
    }

    /**
     * Factory method principal. Para planes asimetricos (ej: 100/20).
     */
    public static VelocidadInternet de(int bajadaMbps, int subidaMbps) {
        validarRango("bajada", bajadaMbps);
        validarRango("subida", subidaMbps);

        if (subidaMbps > bajadaMbps) {
            throw new DatoInvalidoException(
                    "La velocidad de subida (" + subidaMbps + " Mbps) no puede ser mayor " +
                            "que la de bajada (" + bajadaMbps + " Mbps)");
        }

        return new VelocidadInternet(bajadaMbps, subidaMbps);
    }

    /**
     * Factory method para planes simetricos (bajada = subida).
     * Comun en fibra optica empresarial.
     */
    public static VelocidadInternet simetrica(int mbps) {
        return de(mbps, mbps);
    }

    private static void validarRango(String nombre, int mbps) {
        if (mbps < MINIMO_MBPS) {
            throw new DatoInvalidoException(
                    "La velocidad de " + nombre + " debe ser al menos " + MINIMO_MBPS +
                            " Mbps, recibido: " + mbps);
        }
        if (mbps > MAXIMO_MBPS) {
            throw new DatoInvalidoException(
                    "La velocidad de " + nombre + " no puede superar " + MAXIMO_MBPS +
                            " Mbps, recibido: " + mbps);
        }
    }

    // ============================================================
    // Consultas
    // ============================================================

    public int bajadaMbps() {
        return bajadaMbps;
    }

    public int subidaMbps() {
        return subidaMbps;
    }

    public boolean esSimetrica() {
        return bajadaMbps == subidaMbps;
    }

    public boolean esMasRapidaQue(VelocidadInternet otra) {
        Objects.requireNonNull(otra, "No se puede comparar con null");
        // Comparamos por bajada (lo que percibe el cliente)
        return this.bajadaMbps > otra.bajadaMbps;
    }

    /**
     * Formato legible para el cliente: "100 Mbps ↓ / 20 Mbps ↑"
     */
    public String formato() {
        return bajadaMbps + " Mbps ↓ / " + subidaMbps + " Mbps ↑";
    }

    /**
     * Formato corto para listados: "100/20"
     */
    public String formatoCorto() {
        return bajadaMbps + "/" + subidaMbps;
    }

    // ============================================================
    // Igualdad por valor (ambos campos)
    // ============================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VelocidadInternet that)) return false;
        return bajadaMbps == that.bajadaMbps && subidaMbps == that.subidaMbps;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bajadaMbps, subidaMbps);
    }

    @Override
    public String toString() {
        return formato();
    }
}