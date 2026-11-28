package com.wixnetworks.isp.planes.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Todos los campos son opcionales: solo se actualiza lo que viene.
 * incluyeHD es Boolean (no boolean) para distinguir "no cambiar" de "setear false".
 */
@Schema(description = "Datos a actualizar en un plan de TV (todos opcionales)")
public record CambiarDatosPlanTVRequest(

        @Schema(description = "Nuevo nombre", example = "Plan TV 100 HD")
        @Size(min = 3, max = 100)
        String nombre,

        @Schema(description = "Nueva descripcion", example = "Ahora con HD")
        @Size(max = 500)
        String descripcion,

        @Schema(description = "Nuevo precio mensual en COP", example = "55000")
        @DecimalMin(value = "1")
        BigDecimal precioMensual,

        @Schema(description = "Nueva cantidad de canales", example = "100")
        @Min(value = 1) @Max(value = 500)
        Integer cantidadCanales,

        @Schema(description = "Incluye canales HD", example = "true")
        Boolean incluyeHD,

        @Schema(description = "Nuevo proveedor", example = "DIRECTV")
        @Size(min = 2, max = 50)
        String proveedor,

        @Schema(description = "Nuevos dispositivos simultaneos", example = "4")
        @Min(value = 1) @Max(value = 10)
        Integer dispositivosSimultaneos
) {}
