package com.wixnetworks.isp.planes.infrastructure.web;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarAsignacionUseCase;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase.AsignarPlanCommand;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarAsignacionUseCase;
import com.wixnetworks.isp.planes.infrastructure.web.dto.AsignarPlanRequest;
import com.wixnetworks.isp.planes.infrastructure.web.dto.PlanAsignadoResponse;
import com.wixnetworks.isp.planes.infrastructure.web.mapper.PlanesWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/asignaciones")
@Tag(name = "Asignaciones", description = "Gestion de asignaciones de planes a clientes")
public class PlanAsignadoController {

    private final AsignarPlanUseCase asignarUseCase;
    private final ActualizarAsignacionUseCase actualizarUseCase;
    private final ConsultarAsignacionUseCase consultarUseCase;
    private final PlanesWebMapper mapper;

    public PlanAsignadoController(AsignarPlanUseCase asignarUseCase,
                                    ActualizarAsignacionUseCase actualizarUseCase,
                                    ConsultarAsignacionUseCase consultarUseCase,
                                    PlanesWebMapper mapper) {
        this.asignarUseCase = asignarUseCase;
        this.actualizarUseCase = actualizarUseCase;
        this.consultarUseCase = consultarUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Asignar un plan a un cliente")
    public PlanAsignadoResponse asignar(@Valid @RequestBody AsignarPlanRequest request) {
        AsignarPlanCommand comando = new AsignarPlanCommand(
                request.clienteId(),
                request.tipoServicio(),
                request.planId(),
                request.fechaInicio()
        );
        PlanAsignado asignacion = asignarUseCase.ejecutar(comando);
        return mapper.aResponse(asignacion);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener asignacion por id")
    public PlanAsignadoResponse obtenerPorId(@PathVariable UUID id) {
        return mapper.aResponse(consultarUseCase.obtenerPorId(id));
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Listar todas las asignaciones de un cliente (activas y canceladas)")
    public List<PlanAsignadoResponse> listarPorCliente(@PathVariable UUID clienteId) {
        return consultarUseCase.listarPorCliente(clienteId).stream()
                .map(mapper::aResponse).toList();
    }

    @GetMapping("/cliente/{clienteId}/activas")
    @Operation(summary = "Listar solo las asignaciones ACTIVAS de un cliente")
    public List<PlanAsignadoResponse> listarActivasPorCliente(@PathVariable UUID clienteId) {
        return consultarUseCase.listarActivasPorCliente(clienteId).stream()
                .map(mapper::aResponse).toList();
    }

    @GetMapping
    @Operation(summary = "Listar asignaciones filtradas por tipo de servicio")
    public List<PlanAsignadoResponse> listarPorTipo(@RequestParam TipoServicio tipoServicio) {
        return consultarUseCase.listarPorTipoServicio(tipoServicio).stream()
                .map(mapper::aResponse).toList();
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar una asignacion (terminal, no se puede reactivar)")
    public PlanAsignadoResponse cancelar(@PathVariable UUID id) {
        return mapper.aResponse(actualizarUseCase.cancelar(id));
    }
}
