package com.geotour.api.service;

import com.geotour.api.dto.CambiarEstadoReservaDTO;
import com.geotour.api.dto.ReservaDTO;
import com.geotour.api.dto.ReservaResponseDTO;
import com.geotour.api.entity.Destino;
import com.geotour.api.entity.Reserva;
import com.geotour.api.entity.Usuario;
import com.geotour.api.entity.enums.EstadoReserva;
import com.geotour.api.exception.BadRequestException;
import com.geotour.api.exception.ConflictException;
import com.geotour.api.exception.ResourceNotFoundException;
import com.geotour.api.mapper.DtoMapper;
import com.geotour.api.repository.DestinoRepository;
import com.geotour.api.repository.ReservaRepository;
import com.geotour.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservaService {

    private static final List<EstadoReserva> ESTADOS_ACTIVOS =
            List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DestinoRepository destinoRepository;
    private final DtoMapper dtoMapper;
    private final TiempoService tiempoService;

    @Transactional
    public ReservaResponseDTO crear(ReservaDTO dto, String emailUsuario) {
        tiempoService.validarFechaReserva(dto.fechaReserva());

        Usuario usuario = findUsuario(emailUsuario);
        Destino destino = findDestino(dto.destinoId());

        if (!Boolean.TRUE.equals(destino.getActivo())) {
            throw new BadRequestException("El destino no esta activo");
        }

        List<LocalTime> horarios = tiempoService.parsearHorarios(destino.getHorariosDisponibles());
        tiempoService.validarHoraInicio(dto.horaInicio(), horarios);

        int capacidad = destino.getCapacidadPorHorario();
        if (dto.numeroAsistentes() > capacidad) {
            throw new BadRequestException("El numero de asistentes excede la capacidad por horario del destino");
        }

        long reservados = reservaRepository.sumAsistentesPorHorario(
                destino.getId(), dto.fechaReserva(), dto.horaInicio(), ESTADOS_ACTIVOS
        );
        if (reservados + dto.numeroAsistentes() > capacidad) {
            throw new ConflictException("No hay disponibilidad suficiente para la fecha y hora seleccionadas");
        }

        BigDecimal precioTotal = destino.getPrecioBasePorPersona()
                .multiply(BigDecimal.valueOf(dto.numeroAsistentes()))
                .setScale(2, RoundingMode.HALF_UP);

        Reserva reserva = Reserva.builder()
                .codigoReserva(generarCodigoReserva())
                .usuario(usuario)
                .destino(destino)
                .fechaReserva(dto.fechaReserva())
                .horaInicio(dto.horaInicio())
                .numeroAsistentes(dto.numeroAsistentes())
                .precioTotal(precioTotal)
                .notasEspeciales(dto.notasEspeciales())
                .estado(EstadoReserva.PENDIENTE)
                .fechaCreacion(LocalDateTime.now(tiempoService.ZONA_MEXICO))
                .build();

        return dtoMapper.toReservaResponse(reservaRepository.save(reserva));
    }

    public List<ReservaResponseDTO> listarMisReservas(
            String email,
            EstadoReserva estado,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) {
        Usuario usuario = findUsuario(email);
        return reservaRepository.buscarMisReservas(
                usuario.getId(), nombreEstado(estado), fechaDesde, fechaHasta
        )
                .stream()
                .map(dtoMapper::toReservaResponse)
                .toList();
    }

    public List<ReservaResponseDTO> listarTodas(
            Long usuarioId,
            Long destinoId,
            EstadoReserva estado,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String codigoReserva
    ) {
        return reservaRepository.buscar(
                usuarioId, destinoId, nombreEstado(estado), fechaDesde, fechaHasta, codigoReserva
        )
                .stream()
                .map(dtoMapper::toReservaResponse)
                .toList();
    }

    public ReservaResponseDTO obtenerPorCodigo(String codigoReserva) {
        return reservaRepository.findByCodigoReservaIgnoreCase(codigoReserva.trim())
                .map(dtoMapper::toReservaResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada con codigo " + codigoReserva
                ));
    }

    @Transactional
    public ReservaResponseDTO cambiarEstado(Long id, CambiarEstadoReservaDTO dto) {
        Reserva reserva = findById(id);
        reserva.setEstado(dto.estado());
        return dtoMapper.toReservaResponse(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaResponseDTO cancelar(Long id, String emailUsuario, boolean esAdmin) {
        Reserva reserva = findById(id);

        if (!esAdmin && !reserva.getUsuario().getEmail().equalsIgnoreCase(emailUsuario)) {
            throw new AccessDeniedException("No puede cancelar una reserva que pertenece a otro usuario");
        }
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new BadRequestException("La reserva ya se encuentra cancelada");
        }

        reserva.setEstado(EstadoReserva.CANCELADA);
        return dtoMapper.toReservaResponse(reservaRepository.save(reserva));
    }

    @Transactional
    public void eliminar(Long id) {
        reservaRepository.delete(findById(id));
    }

    private String generarCodigoReserva() {
        String codigo;
        do {
            codigo = "GT-MX-" + tiempoService.hoyEnMexico().getYear() + "-"
                    + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        } while (reservaRepository.existsByCodigoReservaIgnoreCase(codigo));
        return codigo;
    }

    private String nombreEstado(EstadoReserva estado) {
        return estado == null ? null : estado.name();
    }

    private Reserva findById(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id " + id));
    }

    private Usuario findUsuario(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con correo " + email));
    }

    private Destino findDestino(Long id) {
        return destinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destino no encontrado con id " + id));
    }
}
