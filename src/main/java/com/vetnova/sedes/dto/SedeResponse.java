package com.vetnova.sedes.dto;

import com.vetnova.sedes.model.Sede;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Contrato publico de este microservicio. Es lo que Agenda y
 * Usuarios y Permisos (Benjamin) reciben al hacer GET /api/sedes/{id}.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SedeResponse {

    private Long idSede;
    private String nombre;
    private String direccion;
    private String telefono;
    private String ciudad;
    private String estado;
    private String ubicacion;
    private String diasAtencion;
    private java.time.LocalTime horaApertura;
    private java.time.LocalTime horaCierre;
    private Integer boxActivos;

    public static SedeResponse fromEntity(Sede sede) {
        return SedeResponse.builder()
                .idSede(sede.getIdSede())
                .nombre(sede.getNombre())
                .direccion(sede.getDireccion())
                .telefono(sede.getTelefono())
                .ciudad(sede.getCiudad())
                .estado(sede.getEstado())
                .ubicacion(sede.getUbicacion())
                .diasAtencion(sede.getDiasAtencion())
                .horaApertura(sede.getHoraApertura())
                .horaCierre(sede.getHoraCierre())
                .boxActivos(sede.getBoxActivos())
                .build();
    }
}
