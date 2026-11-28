package com.wixnetworks.isp.planes.infrastructure.web.dto;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Datos completos de un plan de Internet")
public record PlanInternetResponse(
        UUID id,
        String nombre,
        String descripcion,
        BigDecimal precioMensual,
        String precioMensualFormateado,
        int velocidadBajadaMbps,
        int velocidadSubidaMbps,
        String velocidadFormateada,
        EstadoPlan estado,
        LocalDate fechaCreacion
) {}
