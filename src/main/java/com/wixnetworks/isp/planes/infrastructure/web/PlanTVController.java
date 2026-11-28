package com.wixnetworks.isp.planes.infrastructure.web;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanTVUseCase.CambiarDatosPlanTVCommand;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase.RegistrarPlanTVCommand;
import com.wixnetworks.isp.planes.infrastructure.web.dto.CambiarDatosPlanTVRequest;
import com.wixnetworks.isp.planes.infrastructure.web.dto.PlanTVResponse;
import com.wixnetworks.isp.planes.infrastructure.web.dto.RegistrarPlanTVRequest;
import com.wixnetworks.isp.planes.infrastructure.web.mapper.PlanesWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/planes/tv")
@Tag(name = "Planes TV", description = "Catalogo de planes de TV")
public class PlanTVController {

    private final RegistrarPlanTVUseCase registrarUseCase;
    private final ActualizarPlanTVUseCase actualizarUseCase;
    private final ConsultarPlanTVUseCase consultarUseCase;
    private final PlanesWebMapper mapper;

    public PlanTVController(RegistrarPlanTVUseCase registrarUseCase,
                             ActualizarPlanTVUseCase actualizarUseCase,
                             ConsultarPlanTVUseCase consultarUseCase,
                             PlanesWebMapper mapper) {
        this.registrarUseCase = registrarUseCase;
        this.actualizarUseCase = actualizarUseCase;
        this.consultarUseCase = consultarUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un plan de TV nuevo")
    public PlanTVResponse registrar(@Valid @RequestBody RegistrarPlanTVRequest request) {
        RegistrarPlanTVCommand comando = new RegistrarPlanTVCommand(
                request.nombre(),
                request.descripcion(),
                request.precioMensual(),
                request.cantidadCanales(),
                request.incluyeHD(),
                request.proveedor(),
                request.dispositivosSimultaneos()
        );
        PlanTV plan = registrarUseCase.ejecutar(comando);
        return mapper.aResponse(plan);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener plan de TV por id")
    public PlanTVResponse obtenerPorId(@PathVariable UUID id) {
        return mapper.aResponse(consultarUseCase.obtenerPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar planes de TV, opcionalmente filtrados por estado")
    public List<PlanTVResponse> listar(@RequestParam(required = false) EstadoPlan estado) {
        List<PlanTV> planes = (estado == EstadoPlan.ACTIVO)
                ? consultarUseCase.listarActivos()
                : consultarUseCase.listarTodos();
        return planes.stream().map(mapper::aResponse).toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de un plan de TV (campos opcionales)")
    public PlanTVResponse actualizar(@PathVariable UUID id,
                                      @Valid @RequestBody CambiarDatosPlanTVRequest request) {
        CambiarDatosPlanTVCommand comando = new CambiarDatosPlanTVCommand(
                id,
                request.nombre(),
                request.descripcion(),
                request.precioMensual(),
                request.cantidadCanales(),
                request.incluyeHD(),
                request.proveedor(),
                request.dispositivosSimultaneos()
        );
        return mapper.aResponse(actualizarUseCase.cambiarDatos(comando));
    }

    @PostMapping("/{id}/descontinuar")
    @Operation(summary = "Descontinuar un plan de TV")
    public PlanTVResponse descontinuar(@PathVariable UUID id) {
        return mapper.aResponse(actualizarUseCase.descontinuar(id));
    }

    @PostMapping("/{id}/reactivar")
    @Operation(summary = "Reactivar un plan de TV DESCONTINUADO")
    public PlanTVResponse reactivar(@PathVariable UUID id) {
        return mapper.aResponse(actualizarUseCase.reactivar(id));
    }
}
