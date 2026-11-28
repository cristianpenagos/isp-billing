package com.wixnetworks.isp.planes.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Todos los campos son opcionales: solo se actualiza lo que viene.
 * velocidadBajadaMbps y velocidadSubidaMbps viajan JUNTAS (ambas o ninguna).
 */
@Schema(description = "Datos a actualizar en un plan de Internet (todos opcionales)")
public record CambiarDatosPlanInternetRequest(

        @Schema(description = "Nuevo nombre del plan", example = "Plan Hogar 60")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @Schema(description = "Nueva descripcion", example = "Actualizado con mejor velocidad")
        @Size(max = 500)
        String descripcion,

        @Schema(description = "Nuevo precio mensual en COP", example = "95000")
        @DecimalMin(value = "1", message = "El precio mensual debe ser mayor que cero")
        BigDecimal precioMensual,

        @Schema(description = "Nueva velocidad de bajada en Mbps", example = "60")
        @Min(value = 1) @Max(value = 10000)
        Integer velocidadBajadaMbps,

        @Schema(description = "Nueva velocidad de subida en Mbps", example = "15")
        @Min(value = 1) @Max(value = 10000)
        Integer velocidadSubidaMbps
) {}
