package com.wixnetworks.isp.planes.infrastructure.web.dto;

import com.wixnetworks.isp.planes.domain.model.EstadoAsignacion;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Datos completos de una asignacion de plan a cliente")
public record PlanAsignadoResponse(
        UUID id,
        UUID clienteId,
        TipoServicio tipoServicio,
        UUID planId,
        BigDecimal precioCongelado,
        String precioCongeladoFormateado,
        LocalDate fechaInicio,
        EstadoAsignacion estado,
        LocalDate fechaCancelacion,  // null si esta ACTIVA
        LocalDate fechaRegistro
) {}
