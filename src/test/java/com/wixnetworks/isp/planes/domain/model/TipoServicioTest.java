package com.wixnetworks.isp.planes.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TipoServicioTest {

    @Test
    @DisplayName("INTERNET.esInternet() es true")
    void internetEsInternet() {
        assertThat(TipoServicio.INTERNET.esInternet()).isTrue();
        assertThat(TipoServicio.INTERNET.esTV()).isFalse();
    }

    @Test
    @DisplayName("TV.esTV() es true")
    void tvEsTV() {
        assertThat(TipoServicio.TV.esTV()).isTrue();
        assertThat(TipoServicio.TV.esInternet()).isFalse();
    }

    @Test
    @DisplayName("Tiene exactamente 2 valores por ahora")
    void tieneDosValores() {
        assertThat(TipoServicio.values()).hasSize(2);
    }
}