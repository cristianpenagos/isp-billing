package com.wixnetworks.isp.planes.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wixnetworks.isp.clientes.infrastructure.web.GlobalExceptionHandler;
import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarAsignacionUseCase;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase;
import com.wixnetworks.isp.planes.domain.port.in.AsignarPlanUseCase.AsignarPlanCommand;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarAsignacionUseCase;
import com.wixnetworks.isp.planes.infrastructure.web.dto.AsignarPlanRequest;
import com.wixnetworks.isp.planes.infrastructure.web.mapper.PlanesWebMapper;
import com.wixnetworks.isp.shared.domain.exception.ConflictoEstadoException;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PlanAsignadoController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        })
@Import({PlanesWebMapper.class, GlobalExceptionHandler.class})
class PlanAsignadoControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private AsignarPlanUseCase asignarUseCase;
    @MockBean private ActualizarAsignacionUseCase actualizarUseCase;
    @MockBean private ConsultarAsignacionUseCase consultarUseCase;

    private PlanAsignado asignacionEjemplo(UUID clienteId) {
        return PlanAsignado.crear(
                clienteId, TipoServicio.INTERNET, UUID.randomUUID(),
                Dinero.de(87900), LocalDate.of(2026, 12, 1)
        );
    }

    @Test
    @DisplayName("POST / retorna 201 con la asignacion creada")
    void asignar201() throws Exception {
        UUID clienteId = UUID.randomUUID();
        PlanAsignado asignacion = asignacionEjemplo(clienteId);
        when(asignarUseCase.ejecutar(any(AsignarPlanCommand.class))).thenReturn(asignacion);

        AsignarPlanRequest request = new AsignarPlanRequest(
                clienteId, TipoServicio.INTERNET, UUID.randomUUID(), LocalDate.of(2026, 12, 1)
        );

        mockMvc.perform(post("/api/v1/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(clienteId.toString()))
                .andExpect(jsonPath("$.tipoServicio").value("INTERNET"))
                .andExpect(jsonPath("$.estado").value("ACTIVA"));
    }

    @Test
    @DisplayName("POST / retorna 400 si falta fechaInicio")
    void asignar400SiFaltaFecha() throws Exception {
        String bodyInvalido = """
                {"clienteId":"a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                 "tipoServicio":"INTERNET",
                 "planId":"f9e8d7c6-b5a4-3210-9876-fedcba012345",
                 "fechaInicio":null}""";

        mockMvc.perform(post("/api/v1/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresCampos.fechaInicio").exists());
    }

    @Test
    @DisplayName("POST / retorna 404 cuando el cliente no existe")
    void asignar404SiClienteNoExiste() throws Exception {
        when(asignarUseCase.ejecutar(any(AsignarPlanCommand.class)))
                .thenThrow(new RecursoNoEncontradoException("No existe cliente"));

        AsignarPlanRequest request = new AsignarPlanRequest(
                UUID.randomUUID(), TipoServicio.INTERNET, UUID.randomUUID(), LocalDate.now()
        );

        mockMvc.perform(post("/api/v1/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST / retorna 409 si el cliente ya tiene activa del mismo tipo")
    void asignar409SiDuplicado() throws Exception {
        when(asignarUseCase.ejecutar(any(AsignarPlanCommand.class)))
                .thenThrow(new ConflictoEstadoException("Ya tiene INTERNET activo"));

        AsignarPlanRequest request = new AsignarPlanRequest(
                UUID.randomUUID(), TipoServicio.INTERNET, UUID.randomUUID(), LocalDate.now()
        );

        mockMvc.perform(post("/api/v1/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /cliente/{clienteId} lista todas las asignaciones del cliente")
    void listarPorCliente() throws Exception {
        UUID clienteId = UUID.randomUUID();
        when(consultarUseCase.listarPorCliente(clienteId))
                .thenReturn(List.of(asignacionEjemplo(clienteId)));

        mockMvc.perform(get("/api/v1/asignaciones/cliente/{id}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /cliente/{clienteId}/activas lista solo las activas")
    void listarActivasPorCliente() throws Exception {
        UUID clienteId = UUID.randomUUID();
        when(consultarUseCase.listarActivasPorCliente(clienteId))
                .thenReturn(List.of(asignacionEjemplo(clienteId)));

        mockMvc.perform(get("/api/v1/asignaciones/cliente/{id}/activas", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("POST /{id}/cancelar retorna 200 con la asignacion cancelada")
    void cancelar200() throws Exception {
        PlanAsignado asignacion = asignacionEjemplo(UUID.randomUUID());
        asignacion.cancelar();
        when(actualizarUseCase.cancelar(any(UUID.class))).thenReturn(asignacion);

        mockMvc.perform(post("/api/v1/asignaciones/{id}/cancelar", UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"))
                .andExpect(jsonPath("$.fechaCancelacion").exists());
    }
}
