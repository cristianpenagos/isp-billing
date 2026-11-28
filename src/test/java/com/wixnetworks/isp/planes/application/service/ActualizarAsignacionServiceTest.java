package com.wixnetworks.isp.planes.application.service;

import com.wixnetworks.isp.planes.domain.model.PlanAsignado;
import com.wixnetworks.isp.planes.domain.model.TipoServicio;
import com.wixnetworks.isp.planes.domain.port.out.PlanAsignadoRepository;
import com.wixnetworks.isp.shared.domain.exception.RecursoNoEncontradoException;
import com.wixnetworks.isp.shared.domain.valueobject.Dinero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActualizarAsignacionServiceTest {

    @Mock private PlanAsignadoRepository repository;
    private ActualizarAsignacionService service;

    @BeforeEach
    void setUp() {
        service = new ActualizarAsignacionService(repository);
    }

    @Test
    @DisplayName("Cancela una asignacion activa")
    void cancelaOK() {
        PlanAsignado asignacion = PlanAsignado.crear(
                UUID.randomUUID(), TipoServicio.INTERNET, UUID.randomUUID(),
                Dinero.de(87900), LocalDate.of(2026, 11, 1)
        );
        when(repository.buscarPorId(asignacion.id())).thenReturn(Optional.of(asignacion));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        PlanAsignado result = service.cancelar(asignacion.id());

        assertThat(result.estaCancelada()).isTrue();
        assertThat(result.fechaCancelacion()).isPresent();
    }

    @Test
    @DisplayName("Lanza RecursoNoEncontrado si la asignacion no existe")
    void falloSiNoExiste() {
        UUID id = UUID.randomUUID();
        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelar(id))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
