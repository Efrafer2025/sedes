package com.vetnova.sedes.service.impl;

import com.vetnova.sedes.dto.SedeRequest;
import com.vetnova.sedes.dto.SedeResponse;
import com.vetnova.sedes.dto.ConfiguracionSedeRequest;
import com.vetnova.sedes.exception.ResourceNotFoundException;
import com.vetnova.sedes.model.Sede;
import com.vetnova.sedes.repository.SedeRepository;
import com.vetnova.sedes.service.SedeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SedeServiceImpl implements SedeService {

    private final SedeRepository sedeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SedeResponse> listar() {
        return sedeRepository.findAll().stream()
                .map(SedeResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SedeResponse> listarActivas() {
        return sedeRepository.findByEstado("ACTIVA").stream()
                .map(SedeResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SedeResponse buscarPorId(Long id) {
        Sede sede = obtenerSede(id);
        if (!"ACTIVA".equals(sede.getEstado())) {
            throw new ResourceNotFoundException("Sede activa no encontrada con id " + id);
        }
        return SedeResponse.fromEntity(sede);
    }

    @Override
    public SedeResponse crear(SedeRequest request) {
        Sede sede = Sede.builder()
                .nombre(request.getNombre().trim())
                .direccion(request.getDireccion().trim())
                .telefono(request.getTelefono())
                .ciudad(request.getCiudad())
                .ubicacion(request.getUbicacion())
                .estado("ACTIVA")
                .build();
        Sede guardada = sedeRepository.save(sede);
        log.info("Sede creada idSede={} ciudad={}", guardada.getIdSede(), guardada.getCiudad());
        return SedeResponse.fromEntity(guardada);
    }

    @Override
    public SedeResponse actualizar(Long id, SedeRequest request) {
        Sede sede = obtenerSede(id);
        sede.setNombre(request.getNombre().trim());
        sede.setDireccion(request.getDireccion().trim());
        sede.setTelefono(request.getTelefono());
        sede.setCiudad(request.getCiudad());
        sede.setUbicacion(request.getUbicacion());
        Sede guardada = sedeRepository.save(sede);
        log.info("Sede actualizada idSede={}", id);
        return SedeResponse.fromEntity(guardada);
    }

    @Override
    public void desactivar(Long id) {
        Sede sede = obtenerSede(id);
        sede.setEstado("INACTIVA");
        sedeRepository.save(sede);
        log.info("Sede desactivada idSede={}", id);
    }

    @Override
    public SedeResponse reactivar(Long id) {
        Sede sede = obtenerSede(id);
        sede.setEstado("ACTIVA");
        Sede guardada = sedeRepository.save(sede);
        log.info("Sede reactivada idSede={}", id);
        return SedeResponse.fromEntity(guardada);
    }

    @Override
    public SedeResponse configurarAtencion(Long id, ConfiguracionSedeRequest request) {
        if (!request.getHoraCierre().isAfter(request.getHoraApertura())) {
            throw new IllegalArgumentException("La hora de cierre debe ser posterior a la apertura");
        }
        Sede sede = obtenerSede(id);
        sede.setDiasAtencion(request.getDiasAtencion());
        sede.setHoraApertura(request.getHoraApertura());
        sede.setHoraCierre(request.getHoraCierre());
        sede.setBoxActivos(request.getBoxActivos());
        return SedeResponse.fromEntity(sedeRepository.save(sede));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verificarUbicacion(Long id) {
        Sede sede = obtenerSede(id);
        if (sede.getUbicacion() == null || sede.getUbicacion().isBlank()) {
            return false;
        }
        try {
            String[] coordenadas = sede.getUbicacion().split(",");
            double latitud = Double.parseDouble(coordenadas[0].trim());
            double longitud = Double.parseDouble(coordenadas[1].trim());
            return coordenadas.length == 2
                    && latitud >= -90 && latitud <= 90
                    && longitud >= -180 && longitud <= 180;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(Long id) {
        return sedeRepository.existsByIdSedeAndEstado(id, "ACTIVA");
    }

    private Sede obtenerSede(Long id) {
        return sedeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada con id " + id));
    }
}
