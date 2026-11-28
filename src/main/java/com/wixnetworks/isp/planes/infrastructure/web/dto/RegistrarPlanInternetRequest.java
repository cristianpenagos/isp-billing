package com.wixnetworks.isp.planes.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar un plan de Internet nuevo")
public record RegistrarPlanInternetRequest(

        @Schema(description = "Nombre del plan", example = "Plan Hogar 50")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @Schema(description = "Descripcion opcional", example = "Plan basico para hogares")
        @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
        String descripcion,

        @Schema(description = "Precio mensual en COP", example = "87900")
        @NotNull(message = "El precio mensual es obligatorio")
        @DecimalMin(value = "1", message = "El precio mensual debe ser mayor que cero")
        BigDecimal precioMensual,

        @Schema(description = "Velocidad de bajada en Mbps", example = "50")
        @Min(value = 1, message = "La velocidad de bajada debe ser al menos 1 Mbps")
        @Max(value = 10000, message = "La velocidad de bajada no puede superar 10000 Mbps")
        int velocidadBajadaMbps,

        @Schema(description = "Velocidad de subida en Mbps", example = "10")
        @Min(value = 1, message = "La velocidad de subida debe ser al menos 1 Mbps")
        @Max(value = 10000, message = "La velocidad de subida no puede superar 10000 Mbps")
        int velocidadSubidaMbps
) {}
