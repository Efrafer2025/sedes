CREATE TABLE sede (
    id_sede BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    direccion VARCHAR(250) NOT NULL,
    telefono VARCHAR(30),
    ciudad VARCHAR(100),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
    ubicacion VARCHAR(150),
    dias_atencion VARCHAR(100) NOT NULL DEFAULT 'LUNES,MARTES,MIERCOLES,JUEVES,VIERNES',
    hora_apertura TIME NOT NULL DEFAULT '09:00:00',
    hora_cierre TIME NOT NULL DEFAULT '18:00:00',
    box_activos INT NOT NULL DEFAULT 0,
    version BIGINT,
    PRIMARY KEY (id_sede),
    CONSTRAINT chk_sede_estado CHECK (estado IN ('ACTIVA', 'INACTIVA')),
    CONSTRAINT chk_sede_horario CHECK (hora_cierre > hora_apertura),
    CONSTRAINT chk_sede_boxes CHECK (box_activos >= 0)
);

CREATE INDEX idx_sede_estado ON sede (estado);
CREATE INDEX idx_sede_ciudad ON sede (ciudad);
