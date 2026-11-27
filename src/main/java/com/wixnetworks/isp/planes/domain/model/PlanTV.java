package com.wixnetworks.isp.planes.domain.model;

import com.wixnetworks.isp.shared.domain.exception.DatoInvalidoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Aggregate Root para un plan de television del catalogo.
 *
 * Gemelo conceptual de PlanInternet pero con campos propios:
 *  - cantidadCanales: cuantos canales ofrece
 *  - incluyeHD: si los canales son HD
 *  - proveedor: quien provee el servicio (Claro TV, DIRECTV, etc.)
 *  - dispositivosSimultaneos: cuantos aparatos pueden ver a la vez
 *
 * Reutiliza value objects compartidos:
 *  - Dinero (precio mensual)
 *  - EstadoPlan (ACTIVO/DESCONTINUADO)
 *
 * Es ENTITY (identidad por UUID, no por valor).
 */
public final class PlanTV {

    private static final int NOMBRE_MIN_LONGITUD = 3;
    private static final int NOMBRE_MAX_LONGITUD = 100;
    private static final int DESCRIPCION_MAX_LONGITUD = 500;
    private static final int CANALES_MIN = 1;
    private static final int CANALES_MAX = 500;
    private static final int PROVEEDOR_MIN_LONGITUD = 2;
    private static final int PROVEEDOR_MAX_LONGITUD = 50;
    private static final int DISPOSITIVOS_MIN = 1;
    private static final int DISPOSITIVOS_MAX = 10;

    private final UUID id;
    private String nombre;
    private String descripcion;  // puede ser null
    private Dinero precioMensual;
    private int cantidadCanales;
    private boolean incluyeHD;
    private String proveedor;
    private int dispositivosSimultaneos;
    private EstadoPlan estado;
    private final LocalDate fechaCreacion;

    private PlanTV(UUID id, String nombre, String descripcion, Dinero precioMensual,
                   int cantidadCanales, boolean incluyeHD, String proveedor,
                   int dispositivosSimultaneos, EstadoPlan estado, LocalDate fechaCreacion) {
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

    // ============================================================
    // Factory methods
    // ============================================================

    public static PlanTV crear(String nombre, String descripcion, Dinero precioMensual,
                               int cantidadCanales, boolean incluyeHD, String proveedor,
                               int dispositivosSimultaneos) {
        validarNombre(nombre);
        validarDescripcion(descripcion);
        validarPrecio(precioMensual);
        validarCanales(cantidadCanales);
        validarProveedor(proveedor);
        validarDispositivos(dispositivosSimultaneos);

        return new PlanTV(
                UUID.randomUUID(),
                nombre.trim(),
                normalizarDescripcion(descripcion),
                precioMensual,
                cantidadCanales,
                incluyeHD,
                proveedor.trim(),
                dispositivosSimultaneos,
                EstadoPlan.ACTIVO,
                LocalDate.now()
        );
    }

    public static PlanTV reconstruir(UUID id, String nombre, String descripcion,
                                     Dinero precioMensual, int cantidadCanales,
                                     boolean incluyeHD, String proveedor,
                                     int dispositivosSimultaneos, EstadoPlan estado,
                                     LocalDate fechaCreacion) {
        Objects.requireNonNull(id, "El id no puede ser null");
        Objects.requireNonNull(estado, "El estado no puede ser null");
        Objects.requireNonNull(fechaCreacion, "La fecha de creacion no puede ser null");
        validarNombre(nombre);
        validarDescripcion(descripcion);
        validarPrecio(precioMensual);
        validarCanales(cantidadCanales);
        validarProveedor(proveedor);
        validarDispositivos(dispositivosSimultaneos);

        return new PlanTV(
                id, nombre.trim(), normalizarDescripcion(descripcion), precioMensual,
                cantidadCanales, incluyeHD, proveedor.trim(), dispositivosSimultaneos,
                estado, fechaCreacion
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
        if (limpio.length() < NOMBRE_MIN_LONGITUD || limpio.length() > NOMBRE_MAX_LONGITUD) {
            throw new DatoInvalidoException(
                    "El nombre del plan debe tener entre " + NOMBRE_MIN_LONGITUD +
                            " y " + NOMBRE_MAX_LONGITUD + " caracteres, recibido: " + limpio.length());
        }
    }

    private static void validarDescripcion(String descripcion) {
        if (descripcion != null && descripcion.length() > DESCRIPCION_MAX_LONGITUD) {
            throw new DatoInvalidoException(
                    "La descripcion no puede superar " + DESCRIPCION_MAX_LONGITUD +
                            " caracteres, recibido: " + descripcion.length());
        }
    }

    private static void validarPrecio(Dinero precio) {
        Objects.requireNonNull(precio, "El precio mensual no puede ser null");
        if (precio.esCero()) {
            throw new DatoInvalidoException("El precio mensual no puede ser cero");
        }
    }

    private static void validarCanales(int cantidad) {
        if (cantidad < CANALES_MIN || cantidad > CANALES_MAX) {
            throw new DatoInvalidoException(
                    "La cantidad de canales debe estar entre " + CANALES_MIN +
                            " y " + CANALES_MAX + ", recibido: " + cantidad);
        }
    }

    private static void validarProveedor(String proveedor) {
        if (proveedor == null || proveedor.trim().isEmpty()) {
            throw new DatoInvalidoException("El proveedor es obligatorio");
        }
        String limpio = proveedor.trim();
        if (limpio.length() < PROVEEDOR_MIN_LONGITUD || limpio.length() > PROVEEDOR_MAX_LONGITUD) {
            throw new DatoInvalidoException(
                    "El proveedor debe tener entre " + PROVEEDOR_MIN_LONGITUD +
                            " y " + PROVEEDOR_MAX_LONGITUD + " caracteres, recibido: " + limpio.length());
        }
    }

    private static void validarDispositivos(int cantidad) {
        if (cantidad < DISPOSITIVOS_MIN || cantidad > DISPOSITIVOS_MAX) {
            throw new DatoInvalidoException(
                    "Los dispositivos simultaneos deben estar entre " + DISPOSITIVOS_MIN +
                            " y " + DISPOSITIVOS_MAX + ", recibido: " + cantidad);
        }
    }

    private static String normalizarDescripcion(String descripcion) {
        if (descripcion == null) return null;
        String limpio = descripcion.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    // ============================================================
    // Cambios de estado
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
        validarPrecio(nuevoPrecio);
        this.precioMensual = nuevoPrecio;
    }

    public void cambiarCantidadCanales(int nuevaCantidad) {
        validarCanales(nuevaCantidad);
        this.cantidadCanales = nuevaCantidad;
    }

    public void cambiarIncluyeHD(boolean incluye) {
        this.incluyeHD = incluye;
    }

    public void cambiarProveedor(String nuevoProveedor) {
        validarProveedor(nuevoProveedor);
        this.proveedor = nuevoProveedor.trim();
    }

    public void cambiarDispositivosSimultaneos(int cantidad) {
        validarDispositivos(cantidad);
        this.dispositivosSimultaneos = cantidad;
    }

    // ============================================================
    // Consultas
    // ============================================================

    public UUID id() { return id; }
    public String nombre() { return nombre; }
    public Optional<String> descripcion() { return Optional.ofNullable(descripcion); }
    public Dinero precioMensual() { return precioMensual; }
    public int cantidadCanales() { return cantidadCanales; }
    public boolean incluyeHD() { return incluyeHD; }
    public String proveedor() { return proveedor; }
    public int dispositivosSimultaneos() { return dispositivosSimultaneos; }
    public EstadoPlan estado() { return estado; }
    public LocalDate fechaCreacion() { return fechaCreacion; }

    public boolean puedeSerContratado() {
        return estado.puedeSerContratado();
    }

    // ============================================================
    // Igualdad por IDENTIDAD (UUID)
    // ============================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanTV that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        String hd = incluyeHD ? "HD" : "SD";
        return "PlanTV[" + nombre + ", " + cantidadCanales + " canales " + hd +
                ", " + proveedor + ", " + precioMensual.formato() + ", " + estado + "]";
    }
}