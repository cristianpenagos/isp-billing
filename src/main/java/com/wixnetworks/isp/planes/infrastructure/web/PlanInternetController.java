package com.wixnetworks.isp.planes.infrastructure.web;

import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanInternetUseCase.CambiarDatosPlanInternetCommand;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase.RegistrarPlanInternetCommand;
import com.wixnetworks.isp.planes.infrastructure.web.dto.CambiarDatosPlanInternetRequest;
import com.wixnetworks.isp.planes.infrastructure.web.dto.PlanInternetResponse;
import com.wixnetworks.isp.planes.infrastructure.web.dto.RegistrarPlanInternetRequest;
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
@RequestMapping("/api/v1/planes/internet")
@Tag(name = "Planes Internet", description = "Catalogo de planes de Internet")
public class PlanInternetController {

    private final RegistrarPlanInternetUseCase registrarUseCase;
    private final ActualizarPlanInternetUseCase actualizarUseCase;
    private final ConsultarPlanInternetUseCase consultarUseCase;
    private final PlanesWebMapper mapper;

    public PlanInternetController(RegistrarPlanInternetUseCase registrarUseCase,
                                   ActualizarPlanInternetUseCase actualizarUseCase,
                                   ConsultarPlanInternetUseCase consultarUseCase,
                                   PlanesWebMapper mapper) {
        this.registrarUseCase = registrarUseCase;
        this.actualizarUseCase = actualizarUseCase;
        this.consultarUseCase = consultarUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un plan de Internet nuevo")
    public PlanInternetResponse registrar(@Valid @RequestBody RegistrarPlanInternetRequest request) {
        RegistrarPlanInternetCommand comando = new RegistrarPlanInternetCommand(
                request.nombre(),
                request.descripcion(),
                request.precioMensual(),
                request.velocidadBajadaMbps(),
                request.velocidadSubidaMbps()
        );
        PlanInternet plan = registrarUseCase.ejecutar(comando);
        return mapper.aResponse(plan);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener plan de Internet por id")
    public PlanInternetResponse obtenerPorId(@PathVariable UUID id) {
        return mapper.aResponse(consultarUseCase.obtenerPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar planes de Internet, opcionalmente filtrados por estado")
    public List<PlanInternetResponse> listar(@RequestParam(required = false) EstadoPlan estado) {
        List<PlanInternet> planes = (estado == EstadoPlan.ACTIVO)
                ? consultarUseCase.listarActivos()
                : consultarUseCase.listarTodos();
        return planes.stream().map(mapper::aResponse).toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de un plan de Internet (campos opcionales)")
    public PlanInternetResponse actualizar(@PathVariable UUID id,
                                            @Valid @RequestBody CambiarDatosPlanInternetRequest request) {
        CambiarDatosPlanInternetCommand comando = new CambiarDatosPlanInternetCommand(
                id,
                request.nombre(),
                request.descripcion(),
                request.precioMensual(),
                request.velocidadBajadaMbps(),
                request.velocidadSubidaMbps()
        );
        return mapper.aResponse(actualizarUseCase.cambiarDatos(comando));
    }

    @PostMapping("/{id}/descontinuar")
    @Operation(summary = "Descontinuar un plan de Internet (no se puede asignar a clientes nuevos)")
    public PlanInternetResponse descontinuar(@PathVariable UUID id) {
        return mapper.aResponse(actualizarUseCase.descontinuar(id));
    }

    @PostMapping("/{id}/reactivar")
    @Operation(summary = "Reactivar un plan de Internet DESCONTINUADO")
    public PlanInternetResponse reactivar(@PathVariable UUID id) {
        return mapper.aResponse(actualizarUseCase.reactivar(id));
    }
}
