package com.wixnetworks.isp.planes.infrastructure.web.dto;

import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Datos para asignar un plan a un cliente")
public record AsignarPlanRequest(

        @Schema(description = "Id del cliente", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
        @NotNull(message = "El id del cliente es obligatorio")
        UUID clienteId,

        @Schema(description = "Tipo de servicio: INTERNET o TV", example = "INTERNET")
        @NotNull(message = "El tipo de servicio es obligatorio")
        TipoServicio tipoServicio,

        @Schema(description = "Id del plan (del catalogo correspondiente al tipoServicio)",
                example = "f9e8d7c6-b5a4-3210-9876-fedcba012345")
        @NotNull(message = "El id del plan es obligatorio")
        UUID planId,

        @Schema(description = "Fecha de inicio del servicio", example = "2026-12-01")
        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio
) {}
