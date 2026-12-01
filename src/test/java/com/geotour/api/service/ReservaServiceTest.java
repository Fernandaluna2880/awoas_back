package com.geotour.api.service;

import com.geotour.api.dto.ReservaDTO;
import com.geotour.api.dto.ReservaResponseDTO;
import com.geotour.api.entity.Destino;
import com.geotour.api.entity.Reserva;
import com.geotour.api.entity.Usuario;
import com.geotour.api.entity.enums.EstadoReserva;
import com.geotour.api.exception.BadRequestException;
import com.geotour.api.exception.ConflictException;
import com.geotour.api.mapper.DtoMapper;
import com.geotour.api.repository.DestinoRepository;
import com.geotour.api.repository.ReservaRepository;
import com.geotour.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private DestinoRepository destinoRepository;

    @Mock
    private DtoMapper dtoMapper;

    @Spy
    private TiempoService tiempoService = new TiempoService();

    @InjectMocks
    private ReservaService reservaService;

    @Test
    void crearCalculaPrecioCodigoYAsistentes() {
        Usuario usuario = Usuario.builder().id(1L).email("user@geotour.mx").build();
        Destino destino = destinoConCapacidad(30);
        ReservaDTO dto = dtoCon(LocalTime.of(10, 0), 3);

        stubUsuarioDestino(usuario, destino);
        when(reservaRepository.existsByCodigoReservaIgnoreCase(anyString())).thenReturn(false);
        when(reservaRepository.sumAsistentesPorHorario(any(), any(), any(), anyCollection())).thenReturn(0L);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(dtoMapper.toReservaResponse(any(Reserva.class)))
                .thenReturn(respuesta(dto, new BigDecimal("2550.00")));

        ReservaResponseDTO response = reservaService.crear(dto, "user@geotour.mx");

        ArgumentCaptor<Reserva> captor = ArgumentCaptor.forClass(Reserva.class);
        verify(reservaRepository).save(captor.capture());
        Reserva guardada = captor.getValue();

        assertThat(guardada.getNumeroAsistentes()).isEqualTo(3);
        assertThat(guardada.getHoraInicio()).isEqualTo(LocalTime.of(10, 0));
        assertThat(guardada.getPrecioTotal()).isEqualByComparingTo("2550.00");
        assertThat(guardada.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
        assertThat(guardada.getCodigoReserva()).startsWith("GT-MX-");
        assertThat(guardada.getFechaCreacion()).isNotNull();
        assertThat(response.precioTotal()).isEqualByComparingTo("2550.00");
    }

    @Test
    void crearRechazaHoraFueraDelHorario() {
        Usuario usuario = Usuario.builder().id(1L).email("user@geotour.mx").build();
        Destino destino = destinoConCapacidad(30);
        ReservaDTO dto = dtoCon(LocalTime.of(11, 30), 3);

        stubUsuarioDestino(usuario, destino);

        assertThatThrownBy(() -> reservaService.crear(dto, "user@geotour.mx"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("horarios disponibles");
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crearRechazaSiNoHayCupoReal() {
        Usuario usuario = Usuario.builder().id(1L).email("user@geotour.mx").build();
        Destino destino = destinoConCapacidad(30);
        ReservaDTO dto = dtoCon(LocalTime.of(10, 0), 3);

        stubUsuarioDestino(usuario, destino);
        when(reservaRepository.sumAsistentesPorHorario(any(), any(), any(), anyCollection())).thenReturn(29L);

        assertThatThrownBy(() -> reservaService.crear(dto, "user@geotour.mx"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("No hay disponibilidad");
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crearRechazaExperienciaQueSeTraslapaConOtraDelMismoDia() {
        Usuario usuario = Usuario.builder().id(1L).email("user@geotour.mx").build();
        Destino destino = destinoConCapacidad(30);
        ReservaDTO dto = dtoCon(LocalTime.of(11, 0), 2);

        stubUsuarioDestino(usuario, destino);
        when(reservaRepository.existsByCodigoReservaIgnoreCase(anyString())).thenReturn(false);
        when(reservaRepository.sumAsistentesPorHorario(any(), any(), any(), anyCollection())).thenReturn(0L);
        when(reservaRepository.findActivasPorUsuarioYFecha(
                eq(1L), eq(dto.fechaReserva()), anyCollection()
        )).thenReturn(List.of(reservaCon(usuario)));

        assertThatThrownBy(() -> reservaService.crear(dto, "user@geotour.mx"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Chichen Itza")
                .hasMessageContaining("traslapen");
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void cancelarPermiteAUnAdministradorAunqueNoSeaElDueno() {
        Usuario otro = Usuario.builder().id(2L).email("otro@geotour.mx").build();
        Reserva reserva = reservaCon(otro);

        when(reservaRepository.findById(5L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        reservaService.cancelar(5L, "admin@geotour.mx", true);

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.CANCELADA);
    }

    @Test
    void cancelarRechazaAUnUsuarioQueNoEsElDueno() {
        Usuario otro = Usuario.builder().id(2L).email("otro@geotour.mx").build();
        Reserva reserva = reservaCon(otro);

        when(reservaRepository.findById(5L)).thenReturn(Optional.of(reserva));

        assertThatThrownBy(() -> reservaService.cancelar(5L, "user@geotour.mx", false))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
    }

    @Test
    void cancelarConSieteDiasDeAnticipacionAplicaReembolsoDelSetentaPorCiento() {
        Usuario usuario = Usuario.builder().id(1L).email("user@geotour.mx").build();
        Reserva reserva = reservaCon(
                usuario, LocalDate.now(tiempoService.ZONA_MEXICO).plusDays(10)
        );

        when(reservaRepository.findById(5L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        reservaService.cancelar(5L, "user@geotour.mx", false);

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.CANCELADA);
        assertThat(reserva.getMontoReembolso()).isEqualByComparingTo("1190.00");
    }

    @Test
    void cancelarSinLaAnticipacionRequeridaSeRechaza() {
        Usuario usuario = Usuario.builder().id(1L).email("user@geotour.mx").build();
        Reserva reserva = reservaCon(
                usuario, LocalDate.now(tiempoService.ZONA_MEXICO).plusDays(3)
        );

        when(reservaRepository.findById(5L)).thenReturn(Optional.of(reserva));

        assertThatThrownBy(() -> reservaService.cancelar(5L, "user@geotour.mx", false))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("7 dias");
        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
        verify(reservaRepository, never()).save(any());
    }

    private void stubUsuarioDestino(Usuario usuario, Destino destino) {
        when(usuarioRepository.findByEmailIgnoreCase("user@geotour.mx")).thenReturn(Optional.of(usuario));
        when(destinoRepository.findById(10L)).thenReturn(Optional.of(destino));
    }

    private Destino destinoConCapacidad(int capacidad) {
        return Destino.builder()
                .id(10L)
                .nombre("Chichen Itza")
                .estadoMexico("Yucatan")
                .ciudadMunicipio("Valladolid")
                .precioBasePorPersona(new BigDecimal("850.00"))
                .capacidadPorHorario(capacidad)
                .horariosDisponibles("10:00,12:00,15:00")
                .activo(true)
                .build();
    }

    private ReservaDTO dtoCon(LocalTime hora, int asistentes) {
        return new ReservaDTO(
                10L,
                LocalDate.now(tiempoService.ZONA_MEXICO).plusDays(1),
                hora,
                asistentes,
                "Sin restricciones"
        );
    }

    private Reserva reservaCon(Usuario usuario) {
        return reservaCon(usuario, LocalDate.now(tiempoService.ZONA_MEXICO).plusDays(1));
    }

    private Reserva reservaCon(Usuario usuario, LocalDate fecha) {
        return Reserva.builder()
                .id(5L)
                .codigoReserva("GT-MX-2026-0001")
                .usuario(usuario)
                .destino(destinoConCapacidad(30))
                .fechaReserva(fecha)
                .horaInicio(LocalTime.of(10, 0))
                .numeroAsistentes(2)
                .precioTotal(new BigDecimal("1700.00"))
                .estado(EstadoReserva.PENDIENTE)
                .fechaCreacion(LocalDateTime.now(tiempoService.ZONA_MEXICO))
                .build();
    }

    private ReservaResponseDTO respuesta(ReservaDTO dto, BigDecimal precioTotal) {
        return new ReservaResponseDTO(
                1L, "GT-MX-2026-0001", 1L, "user@geotour.mx", "Usuario Demo",
                10L, "Chichen Itza", "Recorrido guiado", 180,
                dto.fechaReserva(), dto.horaInicio(), dto.numeroAsistentes(),
                precioTotal, BigDecimal.ZERO.setScale(2), dto.notasEspeciales(),
                "PENDIENTE", LocalDateTime.now()
        );
    }
}
