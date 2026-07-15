package com.vetnova.sedes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SedeRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    @Schema(example = "Sede Providencia")
    private String nombre;

    @NotBlank(message = "La direccion es obligatoria")
    @Size(max = 250, message = "La direccion no puede superar 250 caracteres")
    @Schema(example = "Av. Nueva Providencia 1234")
    private String direccion;

    @Pattern(regexp = "^$|^\\+?[0-9]{8,15}$", message = "El telefono debe contener entre 8 y 15 digitos")
    @Schema(example = "+56912345678")
    private String telefono;

    @Size(max = 100, message = "La ciudad no puede superar 100 caracteres")
    @Schema(example = "Santiago")
    private String ciudad;

    @Pattern(regexp = "^$|^-?\\d{1,2}(?:\\.\\d+)?,\\s*-?\\d{1,3}(?:\\.\\d+)?$",
            message = "La ubicacion debe usar el formato latitud,longitud")
    @Schema(description = "Coordenadas en formato latitud,longitud", example = "-33.4289,-70.6090")
    private String ubicacion;
}
