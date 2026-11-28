package com.wixnetworks.isp.planes.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wixnetworks.isp.clientes.infrastructure.web.GlobalExceptionHandler;
import com.wixnetworks.isp.planes.domain.model.PlanTV;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanTVUseCase.RegistrarPlanTVCommand;
import com.wixnetworks.isp.planes.infrastructure.web.dto.RegistrarPlanTVRequest;
import com.wixnetworks.isp.planes.infrastructure.web.mapper.PlanesWebMapper;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PlanTVController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        })
@Import({PlanesWebMapper.class, GlobalExceptionHandler.class})
class PlanTVControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private RegistrarPlanTVUseCase registrarUseCase;
    @MockBean private ActualizarPlanTVUseCase actualizarUseCase;
    @MockBean private ConsultarPlanTVUseCase consultarUseCase;

    private PlanTV planEjemplo() {
        return PlanTV.crear("Plan TV 80", null,
                Dinero.de(45000), 80, false, "Claro TV", 2);
    }

    @Test
    @DisplayName("POST / retorna 201 con el plan TV registrado")
    void registrar201() throws Exception {
        PlanTV plan = planEjemplo();
        when(registrarUseCase.ejecutar(any(RegistrarPlanTVCommand.class))).thenReturn(plan);

        RegistrarPlanTVRequest request = new RegistrarPlanTVRequest(
                "Plan TV 80", null, BigDecimal.valueOf(45000),
                80, false, "Claro TV", 2
        );

        mockMvc.perform(post("/api/v1/planes/tv")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Plan TV 80"))
                .andExpect(jsonPath("$.cantidadCanales").value(80))
                .andExpect(jsonPath("$.proveedor").value("Claro TV"));
    }

    @Test
    @DisplayName("POST / retorna 400 cuando el proveedor viene vacio")
    void registrar400SiProveedorVacio() throws Exception {
        String bodyInvalido = """
                {"nombre":"Plan TV 80","descripcion":null,"precioMensual":45000,
                 "cantidadCanales":80,"incluyeHD":false,"proveedor":"",
                 "dispositivosSimultaneos":2}""";

        mockMvc.perform(post("/api/v1/planes/tv")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresCampos.proveedor").exists());
    }

    @Test
    @DisplayName("GET /{id} retorna 200")
    void obtenerPorId200() throws Exception {
        PlanTV plan = planEjemplo();
        when(consultarUseCase.obtenerPorId(plan.id())).thenReturn(plan);

        mockMvc.perform(get("/api/v1/planes/tv/{id}", plan.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(plan.id().toString()));
    }

    @Test
    @DisplayName("GET /{id} retorna 404 cuando no existe")
    void obtenerPorId404() throws Exception {
        UUID id = UUID.randomUUID();
        when(consultarUseCase.obtenerPorId(id))
                .thenThrow(new RecursoNoEncontradoException("No existe plan de TV con id " + id));

        mockMvc.perform(get("/api/v1/planes/tv/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET / lista todos")
    void listarTodos() throws Exception {
        when(consultarUseCase.listarTodos()).thenReturn(List.of(planEjemplo()));

        mockMvc.perform(get("/api/v1/planes/tv"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("POST /{id}/descontinuar retorna 200")
    void descontinuar200() throws Exception {
        PlanTV plan = planEjemplo();
        plan.descontinuar();
        when(actualizarUseCase.descontinuar(any(UUID.class))).thenReturn(plan);

        mockMvc.perform(post("/api/v1/planes/tv/{id}/descontinuar", UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DESCONTINUADO"));
    }
}
