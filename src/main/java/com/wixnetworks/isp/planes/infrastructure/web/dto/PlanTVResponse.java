package com.wixnetworks.isp.planes.infrastructure.web.dto;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Datos completos de un plan de TV")
public record PlanTVResponse(
        UUID id,
        String nombre,
        String descripcion,
        BigDecimal precioMensual,
        String precioMensualFormateado,
        int cantidadCanales,
        boolean incluyeHD,
        String proveedor,
        int dispositivosSimultaneos,
        EstadoPlan estado,
        LocalDate fechaCreacion
) {}
