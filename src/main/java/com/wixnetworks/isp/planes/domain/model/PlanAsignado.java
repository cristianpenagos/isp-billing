package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Aggregate Root para la asignacion de un plan a un cliente.
 *
 * Conecta tres mundos:
 *  - Cliente (por clienteId)
 *  - Catalogo de planes (por planId, segun tipoServicio)
 *  - Precio: SNAPSHOT del precio al momento de contratar
 *
 * Decisiones de diseno:
 *  - precioCongelado es INMUTABLE: protege al cliente de subidas futuras
 *    del catalogo, y protege la integridad del historial
 *  - fechaInicio sin restriccion de "dia 1" en el dominio: el modulo de
 *    Facturacion decide que facturar segun sus propias reglas
 *  - Al cancelar: estado = CANCELADA, fechaCancelacion = hoy. Es TERMINAL,
 *    no se puede reactivar (preserva historial, nueva contratacion = nueva asignacion)
 *  - Referencias a otros aggregates por UUID, nunca por objeto completo
 *    (principio de aggregates pequenos de DDD)
 *
 * Reglas:
 *  - fechaInicio no puede ser null
 *  - fechaInicio no puede ser mas de 10 anos atras (probable error)
 *  - clienteId, planId, tipoServicio obligatorios
 *  - precioCongelado no puede ser cero o null
 */
public final class PlanAsignado {

    private static final int MAXIMO_ANOS_RETROACTIVO = 10;

    private final UUID id;
    private final UUID clienteId;
    private final TipoServicio tipoServicio;
    private final UUID planId;
    private final Dinero precioCongelado;
    private final LocalDate fechaInicio;
    private EstadoAsignacion estado;
    private LocalDate fechaCancelacion;  // null si estado = ACTIVA
    private final LocalDate fechaRegistro;

    private PlanAsignado(UUID id, UUID clienteId, TipoServicio tipoServicio,
                         UUID planId, Dinero precioCongelado, LocalDate fechaInicio,
                         EstadoAsignacion estado, LocalDate fechaCancelacion,
                         LocalDate fechaRegistro) {
        this.id = id;
        this.clienteId = clienteId;
        this.tipoServicio = tipoServicio;
        this.planId = planId;
        this.precioCongelado = precioCongelado;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.fechaCancelacion = fechaCancelacion;
        this.fechaRegistro = fechaRegistro;
    }

    // ============================================================
    // Factory methods
    // ============================================================

    /**
     * Crea una nueva asignacion ACTIVA.
     * El precio recibido se CONGELA en este punto (snapshot del catalogo).
     */
    public static PlanAsignado crear(UUID clienteId, TipoServicio tipoServicio,
                                     UUID planId, Dinero precioCongelado,
                                     LocalDate fechaInicio) {
        Objects.requireNonNull(clienteId, "El clienteId no puede ser null");
        Objects.requireNonNull(tipoServicio, "El tipoServicio no puede ser null");
        Objects.requireNonNull(planId, "El planId no puede ser null");
        Objects.requireNonNull(precioCongelado, "El precioCongelado no puede ser null");
        Objects.requireNonNull(fechaInicio, "La fechaInicio no puede ser null");

        if (precioCongelado.esCero()) {
            throw new DatoInvalidoException(
                    "El precio congelado no puede ser cero");
        }

        validarFechaInicio(fechaInicio);

        return new PlanAsignado(
                UUID.randomUUID(),
                clienteId,
                tipoServicio,
                planId,
                precioCongelado,
                fechaInicio,
                EstadoAsignacion.ACTIVA,
                null,
                LocalDate.now()
        );
    }

    /**
     * Reconstruye una asignacion desde datos de persistencia.
     */
    public static PlanAsignado reconstruir(UUID id, UUID clienteId,
                                           TipoServicio tipoServicio, UUID planId,
                                           Dinero precioCongelado,
                                           LocalDate fechaInicio,
                                           EstadoAsignacion estado,
                                           LocalDate fechaCancelacion,
                                           LocalDate fechaRegistro) {
        Objects.requireNonNull(id, "El id no puede ser null");
        Objects.requireNonNull(clienteId, "El clienteId no puede ser null");
        Objects.requireNonNull(tipoServicio, "El tipoServicio no puede ser null");
        Objects.requireNonNull(planId, "El planId no puede ser null");
        Objects.requireNonNull(precioCongelado, "El precioCongelado no puede ser null");
        Objects.requireNonNull(fechaInicio, "La fechaInicio no puede ser null");
        Objects.requireNonNull(estado, "El estado no puede ser null");
        Objects.requireNonNull(fechaRegistro, "La fechaRegistro no puede ser null");

        // Validacion de coherencia: si esta CANCELADA debe tener fechaCancelacion
        if (estado == EstadoAsignacion.CANCELADA && fechaCancelacion == null) {
            throw new DatoInvalidoException(
                    "Una asignacion CANCELADA debe tener fechaCancelacion");
        }
        if (estado == EstadoAsignacion.ACTIVA && fechaCancelacion != null) {
            throw new DatoInvalidoException(
                    "Una asignacion ACTIVA no puede tener fechaCancelacion");
        }

        return new PlanAsignado(
                id, clienteId, tipoServicio, planId, precioCongelado,
                fechaInicio, estado, fechaCancelacion, fechaRegistro
        );
    }

    // ============================================================
    // Validaciones privadas
    // ============================================================

    private static void validarFechaInicio(LocalDate fechaInicio) {
        LocalDate limiteAntiguo = LocalDate.now().minusYears(MAXIMO_ANOS_RETROACTIVO);
        if (fechaInicio.isBefore(limiteAntiguo)) {
            throw new DatoInvalidoException(
                    "La fechaInicio no puede ser mas de " + MAXIMO_ANOS_RETROACTIVO +
                            " anos atras, recibido: " + fechaInicio);
        }
    }

    // ============================================================
    // Cambios de estado
    // ============================================================

    /**
     * Cancela la asignacion. Operacion TERMINAL: no se puede revertir.
     * La fechaCancelacion es la fecha de hoy (cuando se ejecuta la cancelacion).
     */
    public void cancelar() {
        this.estado.validarTransicionA(EstadoAsignacion.CANCELADA);
        this.estado = EstadoAsignacion.CANCELADA;
        this.fechaCancelacion = LocalDate.now();
    }

    // ============================================================
    // Consultas
    // ============================================================

    public UUID id() { return id; }
    public UUID clienteId() { return clienteId; }
    public TipoServicio tipoServicio() { return tipoServicio; }
    public UUID planId() { return planId; }
    public Dinero precioCongelado() { return precioCongelado; }
    public LocalDate fechaInicio() { return fechaInicio; }
    public EstadoAsignacion estado() { return estado; }
    public Optional<LocalDate> fechaCancelacion() { return Optional.ofNullable(fechaCancelacion); }
    public LocalDate fechaRegistro() { return fechaRegistro; }

    public boolean estaActiva() {
        return estado.estaActiva();
    }

    public boolean estaCancelada() {
        return estado.estaCancelada();
    }

    /**
     * Verifica si esta asignacion debe ser incluida al facturar el mes dado.
     * Reglas:
     *  - La asignacion ya debe haber comenzado (fechaInicio <= mes a facturar)
     *  - Si fue cancelada, la cancelacion debe ser POSTERIOR al mes a facturar
     *    (el servicio del mes ya pagado se mantiene aunque cancele despues)
     *
     * Nota: el modulo de Facturacion decide que considera "mes". Aqui solo
     * damos la primitiva de consulta sobre un dia cualquiera de ese mes.
     */
    public boolean debeIncluirseEnFacturaDe(LocalDate algunDiaDelMes) {
        Objects.requireNonNull(algunDiaDelMes, "La fecha no puede ser null");

        if (fechaInicio.isAfter(algunDiaDelMes)) {
            return false;  // aun no habia empezado
        }
        if (estado == EstadoAsignacion.ACTIVA) {
            return true;  // activa y ya empezo
        }
        // Cancelada: incluir si la cancelacion fue DESPUES del mes consultado
        return fechaCancelacion.isAfter(algunDiaDelMes);
    }

    // ============================================================
    // Igualdad por identidad (UUID)
    // ============================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanAsignado that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "PlanAsignado[" + tipoServicio + ", planId=" + planId +
                ", precio=" + precioCongelado.formato() +
                ", inicio=" + fechaInicio + ", " + estado + "]";
    }
}