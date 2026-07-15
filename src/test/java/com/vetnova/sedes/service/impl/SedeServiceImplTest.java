package com.vetnova.sedes.service.impl;

import com.vetnova.sedes.dto.SedeRequest;
import com.vetnova.sedes.dto.SedeResponse;
import com.vetnova.sedes.dto.ConfiguracionSedeRequest;
import com.vetnova.sedes.exception.ResourceNotFoundException;
import com.vetnova.sedes.model.Sede;
import com.vetnova.sedes.repository.SedeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del servicio de Sedes usando Mockito para aislar
 * la capa de negocio del repositorio (JPA).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SedeServiceImpl")
class SedeServiceImplTest {

    @Mock
    private SedeRepository sedeRepository;

    @InjectMocks
    private SedeServiceImpl sedeService;

    private Sede sedeActiva;
    private Sede sedeInactiva;

    @BeforeEach
    void setUp() {
        sedeActiva = Sede.builder()
                .idSede(1L)
                .nombre("Sede Providencia")
                .direccion("Av. Providencia 1234")
                .telefono("+56911111111")
                .ciudad("Santiago")
                .estado("ACTIVA")
                .ubicacion("-33.4262,-70.6089")
                .build();

        sedeInactiva = Sede.builder()
                .idSede(2L)
                .nombre("Sede Ñuñoa")
                .direccion("Av. Irarrazaval 2000")
                .telefono("+56922222222")
                .ciudad("Santiago")
                .estado("INACTIVA")
                .ubicacion(null)
                .build();
    }

    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("retorna todas las sedes mapeadas a SedeResponse")
        void listarTodas() {
            when(sedeRepository.findAll()).thenReturn(List.of(sedeActiva, sedeInactiva));

            List<SedeResponse> resultado = sedeService.listar();

            assertThat(resultado).hasSize(2);
            assertThat(resultado).extracting(SedeResponse::getIdSede)
                    .containsExactlyInAnyOrder(1L, 2L);
            verify(sedeRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("retorna lista vacia cuando no hay sedes")
        void listarVacio() {
            when(sedeRepository.findAll()).thenReturn(List.of());

            List<SedeResponse> resultado = sedeService.listar();

            assertThat(resultado).isEmpty();
        }
    }

    @Nested
    @DisplayName("listarActivas()")
    class ListarActivas {

        @Test
        @DisplayName("delega en findByEstado(ACTIVA) y mapea el resultado")
        void listarActivas() {
            when(sedeRepository.findByEstado("ACTIVA")).thenReturn(List.of(sedeActiva));

            List<SedeResponse> resultado = sedeService.listarActivas();

            assertThat(resultado).hasSize(1);
            assertThat(resultado.get(0).getEstado()).isEqualTo("ACTIVA");
            verify(sedeRepository).findByEstado("ACTIVA");
        }
    }

    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("retorna la sede cuando existe")
        void encontrada() {
            when(sedeRepository.findById(1L)).thenReturn(Optional.of(sedeActiva));

            SedeResponse resultado = sedeService.buscarPorId(1L);

            assertThat(resultado.getIdSede()).isEqualTo(1L);
            assertThat(resultado.getNombre()).isEqualTo("Sede Providencia");
        }

        @Test
        @DisplayName("lanza ResourceNotFoundException cuando no existe")
        void noEncontrada() {
            when(sedeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sedeService.buscarPorId(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("crear()")
    class Crear {

        @Test
        @DisplayName("construye la sede en estado ACTIVA y la persiste")
        void creaSedeActiva() {
            SedeRequest request = new SedeRequest("Sede Las Condes", "Av. Apoquindo 5000",
                    "+56933333333", "Santiago", "-33.4,-70.5");

            when(sedeRepository.save(any(Sede.class))).thenAnswer(invocation -> {
                Sede s = invocation.getArgument(0);
                s.setIdSede(10L);
                return s;
            });

            SedeResponse resultado = sedeService.crear(request);

            ArgumentCaptor<Sede> captor = ArgumentCaptor.forClass(Sede.class);
            verify(sedeRepository).save(captor.capture());
            Sede guardada = captor.getValue();

            assertThat(guardada.getEstado()).isEqualTo("ACTIVA");
            assertThat(guardada.getNombre()).isEqualTo("Sede Las Condes");
            assertThat(resultado.getIdSede()).isEqualTo(10L);
        }
    }

    @Nested
    @DisplayName("actualizar()")
    class Actualizar {

        @Test
        @DisplayName("actualiza los campos de una sede existente")
        void actualizaExitosamente() {
            SedeRequest request = new SedeRequest("Nuevo nombre", "Nueva direccion",
                    "+56944444444", "Valparaiso", "-33.0,-71.6");

            when(sedeRepository.findById(1L)).thenReturn(Optional.of(sedeActiva));
            when(sedeRepository.save(any(Sede.class))).thenAnswer(invocation -> invocation.getArgument(0));

            SedeResponse resultado = sedeService.actualizar(1L, request);

            assertThat(resultado.getNombre()).isEqualTo("Nuevo nombre");
            assertThat(resultado.getCiudad()).isEqualTo("Valparaiso");
            verify(sedeRepository).save(sedeActiva);
        }

        @Test
        @DisplayName("lanza ResourceNotFoundException si la sede no existe")
        void noEncontrada() {
            SedeRequest request = new SedeRequest("X", "Y", null, null, null);
            when(sedeRepository.findById(500L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sedeService.actualizar(500L, request))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(sedeRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("desactivar()")
    class Desactivar {

        @Test
        @DisplayName("cambia el estado a INACTIVA y persiste")
        void desactivaSede() {
            when(sedeRepository.findById(1L)).thenReturn(Optional.of(sedeActiva));
            when(sedeRepository.save(any(Sede.class))).thenAnswer(invocation -> invocation.getArgument(0));

            sedeService.desactivar(1L);

            assertThat(sedeActiva.getEstado()).isEqualTo("INACTIVA");
            verify(sedeRepository).save(sedeActiva);
        }

        @Test
        @DisplayName("lanza ResourceNotFoundException si la sede no existe")
        void noEncontrada() {
            when(sedeRepository.findById(anyLong())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sedeService.desactivar(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("verificarUbicacion()")
    class VerificarUbicacion {

        @Test
        @DisplayName("retorna true cuando la ubicacion no esta vacia")
        void ubicacionValida() {
            when(sedeRepository.findById(1L)).thenReturn(Optional.of(sedeActiva));

            assertThat(sedeService.verificarUbicacion(1L)).isTrue();
        }

        @Test
        @DisplayName("retorna false cuando la ubicacion es nula")
        void ubicacionNula() {
            when(sedeRepository.findById(2L)).thenReturn(Optional.of(sedeInactiva));

            assertThat(sedeService.verificarUbicacion(2L)).isFalse();
        }

        @Test
        @DisplayName("retorna false cuando la ubicacion esta en blanco")
        void ubicacionEnBlanco() {
            sedeActiva.setUbicacion("   ");
            when(sedeRepository.findById(1L)).thenReturn(Optional.of(sedeActiva));

            assertThat(sedeService.verificarUbicacion(1L)).isFalse();
        }
    }

    @Nested
    @DisplayName("existe()")
    class Existe {

        @Test
        @DisplayName("retorna true solo para una sede activa")
        void existeTrue() {
            when(sedeRepository.existsByIdSedeAndEstado(1L, "ACTIVA")).thenReturn(true);

            assertThat(sedeService.existe(1L)).isTrue();
        }

        @Test
        @DisplayName("retorna false cuando el repositorio indica que no existe")
        void existeFalse() {
            when(sedeRepository.existsByIdSedeAndEstado(1L, "ACTIVA")).thenReturn(false);

            assertThat(sedeService.existe(1L)).isFalse();
        }
    }

    @Nested
    @DisplayName("HU-18 configuración de atención")
    class ConfiguracionAtencion {
        @Test
        void configuraDiasHorariosYBoxes() {
            ConfiguracionSedeRequest request = new ConfiguracionSedeRequest();
            request.setDiasAtencion("LUNES,MARTES,SABADO");
            request.setHoraApertura(LocalTime.of(8, 30));
            request.setHoraCierre(LocalTime.of(19, 0));
            request.setBoxActivos(4);
            when(sedeRepository.findById(1L)).thenReturn(Optional.of(sedeActiva));
            when(sedeRepository.save(any(Sede.class))).thenAnswer(i -> i.getArgument(0));

            SedeResponse response = sedeService.configurarAtencion(1L, request);

            assertThat(response.getDiasAtencion()).isEqualTo("LUNES,MARTES,SABADO");
            assertThat(response.getBoxActivos()).isEqualTo(4);
            assertThat(response.getHoraApertura()).isEqualTo(LocalTime.of(8, 30));
        }

        @Test
        void rechazaCierreAnteriorAApertura() {
            ConfiguracionSedeRequest request = new ConfiguracionSedeRequest();
            request.setHoraApertura(LocalTime.of(18, 0));
            request.setHoraCierre(LocalTime.of(9, 0));
            assertThatThrownBy(() -> sedeService.configurarAtencion(1L, request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("cierre");
            verify(sedeRepository, never()).save(any());
        }
    }
}
