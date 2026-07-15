package com.vetnova.sedes.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vetnova.sedes.dto.SedeRequest;
import com.vetnova.sedes.dto.SedeResponse;
import com.vetnova.sedes.exception.GlobalExceptionHandler;
import com.vetnova.sedes.exception.ResourceNotFoundException;
import com.vetnova.sedes.service.SedeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de la capa web (controller) con MockMvc en modo standalone,
 * usando Mockito para simular el SedeService y validar el contrato HTTP
 * consumido por Agenda / Usuarios y Permisos / Bodega.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SedeController")
class SedeControllerTest {

    @Mock
    private SedeService sedeService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private SedeResponse sedeResponse;

    @BeforeEach
    void setUp() {
        SedeController controller = new SedeController(sedeService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        sedeResponse = SedeResponse.builder()
                .idSede(1L)
                .nombre("Sede Central")
                .direccion("Av. Principal 100")
                .telefono("+56900000000")
                .ciudad("Santiago")
                .estado("ACTIVA")
                .ubicacion("-33.45,-70.66")
                .build();
    }

    @Test
    @DisplayName("GET /api/sedes retorna todas las sedes por defecto")
    void listarTodas() throws Exception {
        when(sedeService.listar()).thenReturn(List.of(sedeResponse));

        mockMvc.perform(get("/api/sedes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idSede").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Sede Central"));

        verify(sedeService).listar();
    }

    @Test
    @DisplayName("GET /api/sedes?soloActivas=true delega en listarActivas")
    void listarSoloActivas() throws Exception {
        when(sedeService.listarActivas()).thenReturn(List.of(sedeResponse));

        mockMvc.perform(get("/api/sedes").param("soloActivas", "true"))
                .andExpect(status().isOk());

        verify(sedeService).listarActivas();
    }

    @Test
    @DisplayName("GET /api/sedes/{id} retorna la sede solicitada")
    void buscarPorId() throws Exception {
        when(sedeService.buscarPorId(1L)).thenReturn(sedeResponse);

        mockMvc.perform(get("/api/sedes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Sede Central"));
    }

    @Test
    @DisplayName("GET /api/sedes/{id} retorna 404 cuando no existe")
    void buscarPorIdNoEncontrado() throws Exception {
        when(sedeService.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Sede no encontrada con id 99"));

        mockMvc.perform(get("/api/sedes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Sede no encontrada con id 99"));
    }

    @Test
    @DisplayName("GET /api/sedes/{id}/existe retorna el flag de existencia")
    void existe() throws Exception {
        when(sedeService.existe(1L)).thenReturn(true);

        mockMvc.perform(get("/api/sedes/1/existe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.existe").value(true));
    }

    @Test
    @DisplayName("GET /api/sedes/{id}/verificar-ubicacion retorna el flag de ubicacion valida")
    void verificarUbicacion() throws Exception {
        when(sedeService.verificarUbicacion(1L)).thenReturn(true);

        mockMvc.perform(get("/api/sedes/1/verificar-ubicacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ubicacionValida").value(true));
    }

    @Test
    @DisplayName("POST /api/sedes crea una sede y retorna 201")
    void crear() throws Exception {
        SedeRequest request = new SedeRequest("Sede Nueva", "Direccion 1", "+56911112222",
                "Santiago", "-33.1,-70.2");
        when(sedeService.crear(any(SedeRequest.class))).thenReturn(sedeResponse);

        mockMvc.perform(post("/api/sedes")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idSede").value(1));
    }

    @Test
    @DisplayName("POST /api/sedes retorna 400 cuando faltan campos obligatorios")
    void crearInvalido() throws Exception {
        SedeRequest request = new SedeRequest("", "", null, null, null);

        mockMvc.perform(post("/api/sedes")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/sedes/{id} actualiza y retorna 200")
    void actualizar() throws Exception {
        SedeRequest request = new SedeRequest("Sede Editada", "Direccion 2", "+56933334444",
                "Santiago", "-33.2,-70.3");
        when(sedeService.actualizar(eq(1L), any(SedeRequest.class))).thenReturn(sedeResponse);

        mockMvc.perform(put("/api/sedes/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/sedes/{id}/desactivar retorna 204")
    void desactivar() throws Exception {
        mockMvc.perform(patch("/api/sedes/1/desactivar"))
                .andExpect(status().isNoContent());

        verify(sedeService).desactivar(1L);
    }

    @Test
    @DisplayName("HU-18 PUT configuración de atención retorna 200")
    void configurarAtencion() throws Exception {
        when(sedeService.configurarAtencion(eq(1L), any())).thenReturn(sedeResponse);
        mockMvc.perform(put("/api/sedes/1/configuracion-atencion")
                        .contentType("application/json")
                        .content("""
                                {"diasAtencion":"LUNES,MARTES","horaApertura":"09:00:00",
                                 "horaCierre":"18:00:00","boxActivos":3}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("HU-18 rechaza configuración sin días ni horarios")
    void configuracionInvalida() throws Exception {
        mockMvc.perform(put("/api/sedes/1/configuracion-atencion")
                        .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
    }
}
