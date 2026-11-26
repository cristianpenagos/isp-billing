package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Aggregate Root para un plan de internet del catalogo.
 *
 * Es un ENTITY (no value object): tiene identidad propia (UUID) y
 * su ciclo de vida es independiente. Dos planes con mismo nombre y
 * precio son DISTINTOS si tienen UUID distinto.
 *
 * Reglas del negocio:
 *  - Nombre obligatorio entre 3 y 100 caracteres
 *  - Descripcion opcional, maximo 500 caracteres
 *  - Precio y velocidad obligatorios, inmutables como value objects
 *  - Estado inicia en ACTIVO al crear
 *  - Al descontinuar: el plan sale del catalogo publico pero clientes que
 *    ya lo tenian conservan su precio congelado (ver PlanAsignado)
 *  - Cambios de precio/velocidad permitidos aun si esta DESCONTINUADO
 *    (se puede querer reactivar con datos actualizados)
 */
public final class PlanInternet {

    private static final int NOMBRE_MIN_LONGITUD = 3;
    private static final int NOMBRE_MAX_LONGITUD = 100;
    private static final int DESCRIPCION_MAX_LONGITUD = 500;

    private final UUID id;
    private String nombre;
    private String descripcion;  // puede ser null
    private Dinero precioMensual;
    private VelocidadInternet velocidad;
    private EstadoPlan estado;
    private final LocalDate fechaCreacion;

    private PlanInternet(UUID id, String nombre, String descripcion,
                         Dinero precioMensual, VelocidadInternet velocidad,
                         EstadoPlan estado, LocalDate fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioMensual = precioMensual;
        this.velocidad = velocidad;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    // ============================================================
    // Factory methods
    // ============================================================

    /**
     * Crea un plan nuevo. Genera UUID, estado ACTIVO, fecha de hoy.
     * Para planes recien registrados en el catalogo.
     */
    public static PlanInternet crear(String nombre, String descripcion,
                                     Dinero precioMensual,
                                     VelocidadInternet velocidad) {
        validarNombre(nombre);
        validarDescripcion(descripcion);
        Objects.requireNonNull(precioMensual, "El precio mensual no puede ser null");
        Objects.requireNonNull(velocidad, "La velocidad no puede ser null");

        if (precioMensual.esCero()) {
            throw new DatoInvalidoException("El precio mensual no puede ser cero");
        }

        return new PlanInternet(
                UUID.randomUUID(),
                nombre.trim(),
                normalizarDescripcion(descripcion),
                precioMensual,
                velocidad,
                EstadoPlan.ACTIVO,
                LocalDate.now()
        );
    }

    /**
     * Reconstruye un plan desde datos de persistencia.
     * NO genera UUID ni fecha nuevos, respeta lo que viene de BD.
     */
    public static PlanInternet reconstruir(UUID id, String nombre, String descripcion,
                                           Dinero precioMensual,
                                           VelocidadInternet velocidad,
                                           EstadoPlan estado,
                                           LocalDate fechaCreacion) {
        Objects.requireNonNull(id, "El id no puede ser null");
        Objects.requireNonNull(estado, "El estado no puede ser null");
        Objects.requireNonNull(fechaCreacion, "La fecha de creacion no puede ser null");
        validarNombre(nombre);
        validarDescripcion(descripcion);
        Objects.requireNonNull(precioMensual, "El precio mensual no puede ser null");
        Objects.requireNonNull(velocidad, "La velocidad no puede ser null");

        return new PlanInternet(
                id,
                nombre.trim(),
                normalizarDescripcion(descripcion),
                precioMensual,
                velocidad,
                estado,
                fechaCreacion
        );
    }

    // ============================================================
    // Validaciones privadas
    // ============================================================

    private static void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del plan es obligatorio");
        }
        String limpio = nombre.trim();
        if (limpio.length() < NOMBRE_MIN_LONGITUD) {
            throw new DatoInvalidoException(
                    "El nombre del plan debe tener al menos " + NOMBRE_MIN_LONGITUD +
                            " caracteres, recibido: " + limpio.length());
        }
        if (limpio.length() > NOMBRE_MAX_LONGITUD) {
            throw new DatoInvalidoException(
                    "El nombre del plan no puede superar " + NOMBRE_MAX_LONGITUD +
                            " caracteres, recibido: " + limpio.length());
        }
    }

    private static void validarDescripcion(String descripcion) {
        if (descripcion != null && descripcion.length() > DESCRIPCION_MAX_LONGITUD) {
            throw new DatoInvalidoException(
                    "La descripcion no puede superar " + DESCRIPCION_MAX_LONGITUD +
                            " caracteres, recibido: " + descripcion.length());
        }
    }

    private static String normalizarDescripcion(String descripcion) {
        if (descripcion == null) return null;
        String limpio = descripcion.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    // ============================================================
    // Cambios de estado (reglas del enum EstadoPlan)
    // ============================================================

    public void descontinuar() {
        this.estado.validarTransicionA(EstadoPlan.DESCONTINUADO);
        this.estado = EstadoPlan.DESCONTINUADO;
    }

    public void reactivar() {
        this.estado.validarTransicionA(EstadoPlan.ACTIVO);
        this.estado = EstadoPlan.ACTIVO;
    }

    // ============================================================
    // Cambios de datos
    // ============================================================

    public void cambiarNombre(String nuevoNombre) {
        validarNombre(nuevoNombre);
        this.nombre = nuevoNombre.trim();
    }

    public void cambiarDescripcion(String nuevaDescripcion) {
        validarDescripcion(nuevaDescripcion);
        this.descripcion = normalizarDescripcion(nuevaDescripcion);
    }

    public void cambiarPrecio(Dinero nuevoPrecio) {
        Objects.requireNonNull(nuevoPrecio, "El nuevo precio no puede ser null");
        if (nuevoPrecio.esCero()) {
            throw new DatoInvalidoException("El precio mensual no puede ser cero");
        }
        this.precioMensual = nuevoPrecio;
    }

    public void cambiarVelocidad(VelocidadInternet nuevaVelocidad) {
        Objects.requireNonNull(nuevaVelocidad, "La nueva velocidad no puede ser null");
        this.velocidad = nuevaVelocidad;
    }

    // ============================================================
    // Consultas
    // ============================================================

    public UUID id() { return id; }
    public String nombre() { return nombre; }
    public Optional<String> descripcion() { return Optional.ofNullable(descripcion); }
    public Dinero precioMensual() { return precioMensual; }
    public VelocidadInternet velocidad() { return velocidad; }
    public EstadoPlan estado() { return estado; }
    public LocalDate fechaCreacion() { return fechaCreacion; }

    public boolean puedeSerContratado() {
        return estado.puedeSerContratado();
    }

    // ============================================================
    // Igualdad por IDENTIDAD (UUID), no por valor
    // ============================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanInternet that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "PlanInternet[" + nombre + ", " + velocidad.formatoCorto() +
                ", " + precioMensual.formato() + ", " + estado + "]";
    }
}