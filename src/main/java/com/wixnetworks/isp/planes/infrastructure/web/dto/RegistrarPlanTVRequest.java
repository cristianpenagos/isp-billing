package com.wixnetworks.isp.planes.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar un plan de TV nuevo")
public record RegistrarPlanTVRequest(

        @Schema(description = "Nombre del plan", example = "Plan TV 80")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100)
        String nombre,

        @Schema(description = "Descripcion opcional", example = "80 canales SD")
        @Size(max = 500)
        String descripcion,

        @Schema(description = "Precio mensual en COP", example = "45000")
        @NotNull(message = "El precio mensual es obligatorio")
        @DecimalMin(value = "1", message = "El precio mensual debe ser mayor que cero")
        BigDecimal precioMensual,

        @Schema(description = "Cantidad de canales", example = "80")
        @Min(value = 1, message = "La cantidad de canales debe ser al menos 1")
        @Max(value = 500, message = "La cantidad de canales no puede superar 500")
        int cantidadCanales,

        @Schema(description = "Incluye canales HD", example = "false")
        boolean incluyeHD,

        @Schema(description = "Proveedor del servicio", example = "Claro TV")
        @NotBlank(message = "El proveedor es obligatorio")
        @Size(min = 2, max = 50)
        String proveedor,

        @Schema(description = "Dispositivos simultaneos permitidos", example = "2")
        @Min(value = 1) @Max(value = 10)
        int dispositivosSimultaneos
) {}
