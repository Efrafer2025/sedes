package com.vetnova.sedes.controller;

import com.vetnova.sedes.dto.SedeRequest;
import com.vetnova.sedes.dto.SedeResponse;
import com.vetnova.sedes.dto.ConfiguracionSedeRequest;
import com.vetnova.sedes.service.SedeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;

/**
 * Modulo Sedes — casos de uso del Administrador: Acceder sedes, Gestionar sede
 * (Crear/Modificar/Desactivar), Verificar ubicacion.
 *
 * Endpoints de integracion para otros equipos:
 *  - GET /api/sedes/{id}         -> usado por Bodega (transferencias entre sucursales)
 *  - GET /api/sedes/{id}/existe  -> usado por Agenda (Benjamin) al agendar una Cita con idSede
 *                                    y por Usuarios y Permisos (Benjamin) al asignar un usuario a una sede
 */
@RestController
@RequestMapping("/api/sedes")
@RequiredArgsConstructor
@Validated
@Tag(name = "Sedes", description = "Gestion de sedes y validacion de ubicacion")
public class SedeController {

    private final SedeService sedeService;

    @GetMapping
    @Operation(summary = "Listar sedes")
    public ResponseEntity<List<SedeResponse>> listar(
            @RequestParam(required = false, defaultValue = "false") boolean soloActivas) {
        return ResponseEntity.ok(soloActivas ? sedeService.listarActivas() : sedeService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una sede activa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sede encontrada"),
            @ApiResponse(responseCode = "404", description = "Sede inexistente o inactiva", content = @Content)
    })
    public ResponseEntity<SedeResponse> buscarPorId(
            @Parameter(example = "1") @PathVariable @Positive Long id) {
        return ResponseEntity.ok(sedeService.buscarPorId(id));
    }

    @GetMapping("/{id}/existe")
    @Operation(summary = "Verificar si una sede existe y esta activa")
    public ResponseEntity<Map<String, Boolean>> existe(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(Map.of("existe", sedeService.existe(id)));
    }

    @GetMapping("/{id}/verificar-ubicacion")
    @Operation(summary = "Validar coordenadas de la sede")
    public ResponseEntity<Map<String, Boolean>> verificarUbicacion(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(Map.of("ubicacionValida", sedeService.verificarUbicacion(id)));
    }

    @PostMapping
    @Operation(summary = "Crear una sede")
    @ApiResponse(responseCode = "201", description = "Sede creada")
    public ResponseEntity<SedeResponse> crear(@Valid @RequestBody SedeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sedeService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una sede")
    public ResponseEntity<SedeResponse> actualizar(@PathVariable @Positive Long id,
                                                     @Valid @RequestBody SedeRequest request) {
        return ResponseEntity.ok(sedeService.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar logicamente una sede")
    public ResponseEntity<Void> desactivar(@PathVariable @Positive Long id) {
        sedeService.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivar")
    @Operation(summary = "Reactivar una sede")
    public ResponseEntity<SedeResponse> reactivar(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(sedeService.reactivar(id));
    }

    @PutMapping("/{id}/configuracion-atencion")
    @Operation(summary = "Configurar días, horario de atención y boxes activos (HU-18)")
    public ResponseEntity<SedeResponse> configurarAtencion(@PathVariable @Positive Long id,
                                                            @Valid @RequestBody ConfiguracionSedeRequest request) {
        return ResponseEntity.ok(sedeService.configurarAtencion(id, request));
    }
}
