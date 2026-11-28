package com.wixnetworks.isp.planes.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wixnetworks.isp.clientes.infrastructure.web.GlobalExceptionHandler;
import com.wixnetworks.isp.planes.domain.model.EstadoPlan;
import com.wixnetworks.isp.planes.domain.model.PlanInternet;
import com.wixnetworks.isp.planes.domain.model.VelocidadInternet;
import com.wixnetworks.isp.planes.domain.port.in.ActualizarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.ConsultarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase;
import com.wixnetworks.isp.planes.domain.port.in.RegistrarPlanInternetUseCase.RegistrarPlanInternetCommand;
import com.wixnetworks.isp.planes.infrastructure.web.dto.RegistrarPlanInternetRequest;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PlanInternetController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        })
@Import({PlanesWebMapper.class, GlobalExceptionHandler.class})
class PlanInternetControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private RegistrarPlanInternetUseCase registrarUseCase;
    @MockBean private ActualizarPlanInternetUseCase actualizarUseCase;
    @MockBean private ConsultarPlanInternetUseCase consultarUseCase;

    private PlanInternet planEjemplo() {
        return PlanInternet.crear(
                "Plan Hogar 50", "desc",
                Dinero.de(87900), VelocidadInternet.de(50, 10)
        );
    }

    @Test
    @DisplayName("POST / retorna 201 con el plan registrado")
    void registrar201() throws Exception {
        PlanInternet plan = planEjemplo();
        when(registrarUseCase.ejecutar(any(RegistrarPlanInternetCommand.class))).thenReturn(plan);

        RegistrarPlanInternetRequest request = new RegistrarPlanInternetRequest(
                "Plan Hogar 50", "desc", BigDecimal.valueOf(87900), 50, 10
        );

        mockMvc.perform(post("/api/v1/planes/internet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Plan Hogar 50"))
                .andExpect(jsonPath("$.velocidadBajadaMbps").value(50))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @DisplayName("POST / retorna 400 cuando la validacion falla (precio null)")
    void registrar400SiValidacionFalla() throws Exception {
        String bodyInvalido = """
                {"nombre":"Plan X","descripcion":null,"precioMensual":null,
                 "velocidadBajadaMbps":50,"velocidadSubidaMbps":10}""";

        mockMvc.perform(post("/api/v1/planes/internet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresCampos.precioMensual").exists());
    }

    @Test
    @DisplayName("GET /{id} retorna 200 con el plan")
    void obtenerPorId200() throws Exception {
        PlanInternet plan = planEjemplo();
        when(consultarUseCase.obtenerPorId(plan.id())).thenReturn(plan);

        mockMvc.perform(get("/api/v1/planes/internet/{id}", plan.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(plan.id().toString()));
    }

    @Test
    @DisplayName("GET /{id} retorna 404 cuando no existe")
    void obtenerPorId404() throws Exception {
        UUID id = UUID.randomUUID();
        when(consultarUseCase.obtenerPorId(id))
                .thenThrow(new RecursoNoEncontradoException("No existe plan de Internet con id " + id));

        mockMvc.perform(get("/api/v1/planes/internet/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET / lista todos los planes")
    void listarTodos() throws Exception {
        when(consultarUseCase.listarTodos()).thenReturn(List.of(planEjemplo()));

        mockMvc.perform(get("/api/v1/planes/internet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /?estado=ACTIVO delega a listarActivos")
    void listarActivos() throws Exception {
        when(consultarUseCase.listarActivos()).thenReturn(List.of(planEjemplo()));

        mockMvc.perform(get("/api/v1/planes/internet").param("estado", "ACTIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("POST /{id}/descontinuar retorna 200 con el plan actualizado")
    void descontinuar200() throws Exception {
        PlanInternet plan = planEjemplo();
        plan.descontinuar();
        when(actualizarUseCase.descontinuar(any(UUID.class))).thenReturn(plan);

        mockMvc.perform(post("/api/v1/planes/internet/{id}/descontinuar", UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DESCONTINUADO"));
    }

    @Test
    @DisplayName("POST /{id}/reactivar retorna 409 si el plan ya esta ACTIVO")
    void reactivar409() throws Exception {
        when(actualizarUseCase.reactivar(any(UUID.class)))
                .thenThrow(new ConflictoEstadoException("El plan ya esta ACTIVO"));

        mockMvc.perform(post("/api/v1/planes/internet/{id}/reactivar", UUID.randomUUID()))
                .andExpect(status().isConflict());
    }
}
