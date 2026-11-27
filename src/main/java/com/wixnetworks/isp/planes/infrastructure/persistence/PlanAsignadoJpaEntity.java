package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoAsignacion;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * JPA Entity para la tabla planes_asignados.
 *
 * Nota: cliente_id tiene FK dura a clientes(id) con ON DELETE RESTRICT.
 * Pero NO modelamos esa relacion en JPA con @ManyToOne porque los
 * aggregates se referencian por ID, no por objeto (principio DDD).
 */
@Entity
@Table(name = "planes_asignados")
public class PlanAsignadoJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_servicio", nullable = false, length = 20)
    private TipoServicio tipoServicio;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(name = "precio_congelado", nullable = false, precision = 12, scale = 0)
    private BigDecimal precioCongelado;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoAsignacion estado;

    @Column(name = "fecha_cancelacion")  // nullable
    private LocalDate fechaCancelacion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    protected PlanAsignadoJpaEntity() {
    }

    public PlanAsignadoJpaEntity(UUID id, UUID clienteId, TipoServicio tipoServicio,
                                   UUID planId, BigDecimal precioCongelado,
                                   LocalDate fechaInicio, EstadoAsignacion estado,
                                   LocalDate fechaCancelacion, LocalDate fechaRegistro) {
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

    public UUID getId() { return id; }
    public UUID getClienteId() { return clienteId; }
    public TipoServicio getTipoServicio() { return tipoServicio; }
    public UUID getPlanId() { return planId; }
    public BigDecimal getPrecioCongelado() { return precioCongelado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public EstadoAsignacion getEstado() { return estado; }
    public LocalDate getFechaCancelacion() { return fechaCancelacion; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanAsignadoJpaEntity that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
