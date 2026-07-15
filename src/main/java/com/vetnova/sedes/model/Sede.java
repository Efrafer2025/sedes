package com.vetnova.sedes.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalTime;

/**
 * Corresponde a la clase "Sedes" del diagrama de clases.
 * Este microservicio es consumido por Agenda (Cita.idSede) y por
 * Usuarios y Permisos (asignacion de usuarios a una sede), ambos a
 * cargo de Benjamin, mediante los endpoints GET /api/sedes/{id} y
 * GET /api/sedes/{id}/existe.
 */
@Entity
@Table(name = "sede")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sede {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sede")
    private Long idSede;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 250)
    private String direccion;

    @Column(length = 30)
    private String telefono;

    @Column(length = 100)
    private String ciudad;

    // ACTIVA / INACTIVA
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String estado = "ACTIVA";

    // Coordenadas o referencia de ubicacion, usada por verificarUbicacion()
    @Column(length = 150)
    private String ubicacion;

    @Column(name = "dias_atencion", nullable = false, length = 100)
    @Builder.Default
    private String diasAtencion = "LUNES,MARTES,MIERCOLES,JUEVES,VIERNES";

    @Column(name = "hora_apertura", nullable = false)
    @Builder.Default
    private LocalTime horaApertura = LocalTime.of(9, 0);

    @Column(name = "hora_cierre", nullable = false)
    @Builder.Default
    private LocalTime horaCierre = LocalTime.of(18, 0);

    @Column(name = "box_activos", nullable = false)
    @Builder.Default
    private Integer boxActivos = 0;

    @Version
    private Long version;
}
