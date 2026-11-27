-- Migracion V3: Crea las tablas del modulo Planes
--
-- Esta migracion crea:
--  - planes_internet: catalogo de planes de internet
--  - planes_tv: catalogo de planes de television
--  - planes_asignados: asignacion de planes a clientes
--
-- Decisiones de diseno:
--  - FK dura entre planes_asignados.cliente_id y clientes.id con ON DELETE RESTRICT
--  - planId en planes_asignados sin FK (puede apuntar a planes_internet o planes_tv)
--  - Sin DELETE de planes (solo se DESCONTINUAN, preserva historial)
--  - Precios en NUMERIC(12,0): hasta 999 billones COP sin decimales
--
-- Regla sagrada: una vez en produccion, NO se modifica. Crear V4 para cambios.

-- ============================================================================
-- Tabla: planes_internet
-- ============================================================================
CREATE TABLE planes_internet (
                                 id UUID PRIMARY KEY,
                                 nombre VARCHAR(100) NOT NULL,
                                 descripcion VARCHAR(500),
                                 precio_mensual NUMERIC(12,0) NOT NULL,
                                 velocidad_bajada_mbps INTEGER NOT NULL,
                                 velocidad_subida_mbps INTEGER NOT NULL,
                                 estado VARCHAR(20) NOT NULL,
                                 fecha_creacion DATE NOT NULL,

                                 CONSTRAINT chk_estado_plan_internet CHECK (estado IN ('ACTIVO', 'DESCONTINUADO')),
                                 CONSTRAINT chk_velocidades_positivas CHECK (velocidad_bajada_mbps > 0 AND velocidad_subida_mbps > 0),
                                 CONSTRAINT chk_subida_no_mayor_bajada CHECK (velocidad_subida_mbps <= velocidad_bajada_mbps),
                                 CONSTRAINT chk_precio_internet_positivo CHECK (precio_mensual > 0)
);

COMMENT ON TABLE planes_internet IS 'Catalogo de planes de internet';

CREATE INDEX idx_planes_internet_estado ON planes_internet (estado);

-- ============================================================================
-- Tabla: planes_tv
-- ============================================================================
CREATE TABLE planes_tv (
                           id UUID PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           descripcion VARCHAR(500),
                           precio_mensual NUMERIC(12,0) NOT NULL,
                           cantidad_canales INTEGER NOT NULL,
                           incluye_hd BOOLEAN NOT NULL,
                           proveedor VARCHAR(50) NOT NULL,
                           dispositivos_simultaneos INTEGER NOT NULL,
                           estado VARCHAR(20) NOT NULL,
                           fecha_creacion DATE NOT NULL,

                           CONSTRAINT chk_estado_plan_tv CHECK (estado IN ('ACTIVO', 'DESCONTINUADO')),
                           CONSTRAINT chk_canales_positivos CHECK (cantidad_canales > 0 AND cantidad_canales <= 500),
                           CONSTRAINT chk_dispositivos_rango CHECK (dispositivos_simultaneos BETWEEN 1 AND 10),
                           CONSTRAINT chk_precio_tv_positivo CHECK (precio_mensual > 0)
);

COMMENT ON TABLE planes_tv IS 'Catalogo de planes de television';

CREATE INDEX idx_planes_tv_estado ON planes_tv (estado);

-- ============================================================================
-- Tabla: planes_asignados
-- ============================================================================
CREATE TABLE planes_asignados (
                                  id UUID PRIMARY KEY,
                                  cliente_id UUID NOT NULL,
                                  tipo_servicio VARCHAR(20) NOT NULL,
                                  plan_id UUID NOT NULL,
                                  precio_congelado NUMERIC(12,0) NOT NULL,
                                  fecha_inicio DATE NOT NULL,
                                  estado VARCHAR(20) NOT NULL,
                                  fecha_cancelacion DATE,
                                  fecha_registro DATE NOT NULL,

    -- FK dura a clientes: no permite borrar cliente con asignaciones
                                  CONSTRAINT fk_asignado_cliente
                                      FOREIGN KEY (cliente_id)
                                          REFERENCES clientes (id)
                                          ON DELETE RESTRICT,

                                  CONSTRAINT chk_tipo_servicio CHECK (tipo_servicio IN ('INTERNET', 'TV')),
                                  CONSTRAINT chk_estado_asignacion CHECK (estado IN ('ACTIVA', 'CANCELADA')),
                                  CONSTRAINT chk_precio_asignacion_positivo CHECK (precio_congelado > 0),

    -- Coherencia: CANCELADA requiere fecha_cancelacion, ACTIVA no la permite
                                  CONSTRAINT chk_coherencia_cancelacion CHECK (
                                      (estado = 'CANCELADA' AND fecha_cancelacion IS NOT NULL) OR
                                      (estado = 'ACTIVA' AND fecha_cancelacion IS NULL)
                                      )
);

COMMENT ON TABLE planes_asignados IS 'Asignaciones de planes a clientes con precio congelado';

CREATE INDEX idx_asignados_cliente_id ON planes_asignados (cliente_id);
CREATE INDEX idx_asignados_plan_id ON planes_asignados (plan_id);
CREATE INDEX idx_asignados_estado ON planes_asignados (estado);
CREATE INDEX idx_asignados_cliente_estado ON planes_asignados (cliente_id, estado);