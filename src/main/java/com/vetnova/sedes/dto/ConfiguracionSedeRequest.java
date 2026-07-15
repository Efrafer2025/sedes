package com.vetnova.sedes.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalTime;

@Data
public class ConfiguracionSedeRequest {
    @NotBlank(message = "Los días de atención son obligatorios")
    @Pattern(regexp = "(LUNES|MARTES|MIERCOLES|JUEVES|VIERNES|SABADO|DOMINGO)(,(LUNES|MARTES|MIERCOLES|JUEVES|VIERNES|SABADO|DOMINGO))*",
            message = "Use días en mayúsculas separados por coma")
    private String diasAtencion;
    @NotNull private LocalTime horaApertura;
    @NotNull private LocalTime horaCierre;
    @NotNull @Min(0) private Integer boxActivos;
}
