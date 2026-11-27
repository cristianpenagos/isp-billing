package com.wixnetworks.isp.planes.infrastructure.persistence;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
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
 * JPA Entity para la tabla planes_internet.
 *
 * Espejo del aggregate PlanInternet, adaptado para persistencia.
 *
 * Nota: la VelocidadInternet se persiste APLANADA en 2 columnas
 * (velocidad_bajada_mbps, velocidad_subida_mbps). El Dinero se persiste
 * como NUMERIC(12,0).
 */
@Entity
@Table(name = "planes_internet")
public class PlanInternetJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;  // puede ser null

    @Column(name = "precio_mensual", nullable = false, precision = 12, scale = 0)
    private BigDecimal precioMensual;

    @Column(name = "velocidad_bajada_mbps", nullable = false)
    private int velocidadBajadaMbps;

    @Column(name = "velocidad_subida_mbps", nullable = false)
    private int velocidadSubidaMbps;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPlan estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    protected PlanInternetJpaEntity() {
    }

    public PlanInternetJpaEntity(UUID id, String nombre, String descripcion,
                                 BigDecimal precioMensual,
                                 int velocidadBajadaMbps, int velocidadSubidaMbps,
                                 EstadoPlan estado, LocalDate fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioMensual = precioMensual;
        this.velocidadBajadaMbps = velocidadBajadaMbps;
        this.velocidadSubidaMbps = velocidadSubidaMbps;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecioMensual() { return precioMensual; }
    public int getVelocidadBajadaMbps() { return velocidadBajadaMbps; }
    public int getVelocidadSubidaMbps() { return velocidadSubidaMbps; }
    public EstadoPlan getEstado() { return estado; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanInternetJpaEntity that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}