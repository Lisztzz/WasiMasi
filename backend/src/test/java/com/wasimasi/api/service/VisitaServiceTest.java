package com.wasimasi.api.service;

import com.wasimasi.api.dto.VisitaResponseDTO;
import com.wasimasi.api.dto.VisitaRespuestaRequestDTO;
import com.wasimasi.api.mapper.VisitaMapper;
import com.wasimasi.api.mapper.VisitaMapperImpl;
import com.wasimasi.api.model.EstadoPublicacion;
import com.wasimasi.api.model.EstadoVisita;
import com.wasimasi.api.model.Publicacion;
import com.wasimasi.api.model.RolUsuario;
import com.wasimasi.api.model.Usuario;
import com.wasimasi.api.model.Visita;
import com.wasimasi.api.repository.PublicacionRepository;
import com.wasimasi.api.repository.UsuarioRepository;
import com.wasimasi.api.repository.VisitaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Validación TB4 - Estado de la solicitud de visita visto por el estudiante. */
@ExtendWith(MockitoExtension.class)
class VisitaServiceTest {

    private static final Long ANFITRION_ID = 10L;
    private static final Long BUSCADOR_ID = 20L;

    @Mock
    private VisitaRepository visitaRepository;
    @Mock
    private PublicacionRepository publicacionRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private GrupoService grupos;
    @Spy
    private VisitaMapper visitaMapper = new VisitaMapperImpl();

    @InjectMocks
    private VisitaService visitaService;

    private static Publicacion publicacion() {
        Usuario anfitrion = Usuario.builder().id(ANFITRION_ID).nombre("Rosa").rol(RolUsuario.ANFITRION).build();
        return Publicacion.builder().id(1L).anfitrion(anfitrion).zona("Miraflores")
                .precio(new BigDecimal("1100")).estado(EstadoPublicacion.ACTIVA).build();
    }

    private static Visita visita(Long id, EstadoVisita estado, LocalDateTime vistaEn) {
        Usuario buscador = Usuario.builder().id(BUSCADOR_ID).nombre("Sofia").rol(RolUsuario.BUSCADOR).build();
        return Visita.builder().id(id).buscador(buscador).publicacion(publicacion()).estado(estado)
                .fechaHora(LocalDateTime.now().plusDays(2)).creadaEn(LocalDateTime.now().minusHours(1))
                .vistaEn(vistaEn).build();
    }

    @Test
    @DisplayName("TB4 - al abrir su bandeja, el anfitrión marca como vistas las pendientes")
    void bandejaDelAnfitrionMarcaPendientesComoVistas() {
        LocalDateTime antes = LocalDateTime.now().minusDays(1);
        Visita nueva = visita(1L, EstadoVisita.PENDIENTE, null);
        Visita yaVista = visita(2L, EstadoVisita.PENDIENTE, antes);
        Visita confirmada = visita(3L, EstadoVisita.CONFIRMADA, null);
        when(visitaRepository.findByPublicacionAnfitrionIdOrderByCreadaEnDesc(ANFITRION_ID))
                .thenReturn(List.of(nueva, yaVista, confirmada));

        List<VisitaResponseDTO> respuesta = visitaService.misVisitasComoAnfitrion(ANFITRION_ID);

        assertThat(nueva.getVistaEn()).isNotNull();
        assertThat(yaVista.getVistaEn()).isEqualTo(antes);
        assertThat(confirmada.getVistaEn()).isNull();
        assertThat(respuesta).hasSize(3);
        assertThat(respuesta.get(0).getVistaEn()).isNotNull();
    }

    @Test
    @DisplayName("TB4 - el estudiante ve sus solicitudes con la habitación, el precio y si ya fue vista")
    void misSolicitudesDelBuscador() {
        when(visitaRepository.findByBuscadorIdOrderByCreadaEnDesc(BUSCADOR_ID))
                .thenReturn(List.of(visita(1L, EstadoVisita.PENDIENTE, null)));

        List<VisitaResponseDTO> respuesta = visitaService.misSolicitudes(BUSCADOR_ID);

        assertThat(respuesta).hasSize(1);
        assertThat(respuesta.get(0).getZona()).isEqualTo("Miraflores");
        assertThat(respuesta.get(0).getPrecio()).isEqualByComparingTo("1100");
        assertThat(respuesta.get(0).getAnfitrionNombre()).isEqualTo("Rosa");
        assertThat(respuesta.get(0).getVistaEn()).isNull();
    }

    @Test
    @DisplayName("TB4 - responder una solicitud también la marca como vista")
    void responderMarcaComoVista() {
        Visita pendiente = visita(1L, EstadoVisita.PENDIENTE, null);
        when(visitaRepository.findVisitaById(1L)).thenReturn(Optional.of(pendiente));
        when(publicacionRepository.findPublicacionById(1L)).thenReturn(Optional.of(pendiente.getPublicacion()));
        when(visitaRepository.save(any(Visita.class))).thenAnswer(inv -> inv.getArgument(0));
        VisitaRespuestaRequestDTO request = new VisitaRespuestaRequestDTO();
        request.setEstado(EstadoVisita.CONFIRMADA);

        VisitaResponseDTO respuesta = visitaService.responder(ANFITRION_ID, 1L, request);

        assertThat(respuesta.getEstado()).isEqualTo(EstadoVisita.CONFIRMADA);
        assertThat(respuesta.getVistaEn()).isNotNull();
    }
}
