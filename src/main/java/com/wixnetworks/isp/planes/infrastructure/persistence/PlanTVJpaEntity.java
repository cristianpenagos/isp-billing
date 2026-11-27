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

@Entity
@Table(name = "planes_tv")
public class PlanTVJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "precio_mensual", nullable = false, precision = 12, scale = 0)
    private BigDecimal precioMensual;

    @Column(name = "cantidad_canales", nullable = false)
    private int cantidadCanales;

    @Column(name = "incluye_hd", nullable = false)
    private boolean incluyeHD;

    @Column(name = "proveedor", nullable = false, length = 50)
    private String proveedor;

    @Column(name = "dispositivos_simultaneos", nullable = false)
    private int dispositivosSimultaneos;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPlan estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    protected PlanTVJpaEntity() {
    }

    public PlanTVJpaEntity(UUID id, String nombre, String descripcion,
                            BigDecimal precioMensual, int cantidadCanales,
                            boolean incluyeHD, String proveedor,
                            int dispositivosSimultaneos, EstadoPlan estado,
                            LocalDate fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioMensual = precioMensual;
        this.cantidadCanales = cantidadCanales;
        this.incluyeHD = incluyeHD;
        this.proveedor = proveedor;
        this.dispositivosSimultaneos = dispositivosSimultaneos;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecioMensual() { return precioMensual; }
    public int getCantidadCanales() { return cantidadCanales; }
    public boolean isIncluyeHD() { return incluyeHD; }
    public String getProveedor() { return proveedor; }
    public int getDispositivosSimultaneos() { return dispositivosSimultaneos; }
    public EstadoPlan getEstado() { return estado; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanTVJpaEntity that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
