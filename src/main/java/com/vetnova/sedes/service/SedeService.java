package com.vetnova.sedes.service;

import com.vetnova.sedes.dto.SedeRequest;
import com.vetnova.sedes.dto.SedeResponse;
import com.vetnova.sedes.dto.ConfiguracionSedeRequest;

import java.util.List;

public interface SedeService {

    List<SedeResponse> listar();

    List<SedeResponse> listarActivas();

    SedeResponse buscarPorId(Long id);

    SedeResponse crear(SedeRequest request);

    SedeResponse actualizar(Long id, SedeRequest request);

    void desactivar(Long id);

    SedeResponse reactivar(Long id);

    SedeResponse configurarAtencion(Long id, ConfiguracionSedeRequest request);

    boolean verificarUbicacion(Long id);

    boolean existe(Long id);
}
