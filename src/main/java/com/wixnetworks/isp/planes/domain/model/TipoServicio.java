package com.wixnetworks.isp.planes.domain.model;

/**
 * Tipo de servicio que ofrece WIX Networks.
 *
 * Determina a que catalogo apunta el planId en una asignacion:
 *  - INTERNET -> planes_internet (aggregate PlanInternet)
 *  - TV -> planes_tv (aggregate PlanTV)
 *
 * Si en el futuro se agregan nuevos servicios (telefonia, seguridad),
 * se agregan aqui y se crea su aggregate correspondiente.
 */
public enum TipoServicio {
    INTERNET,
    TV;

    public boolean esInternet() {
        return this == INTERNET;
    }

    public boolean esTV() {
        return this == TV;
    }
}