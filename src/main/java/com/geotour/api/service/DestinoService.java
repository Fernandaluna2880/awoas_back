package com.geotour.api.service;

import com.geotour.api.dto.DestinoDTO;
import com.geotour.api.dto.DestinoResponseDTO;
import com.geotour.api.dto.DisponibilidadResponseDTO;
import com.geotour.api.dto.HorarioDisponibleDTO;
import com.geotour.api.entity.Destino;
import com.geotour.api.entity.enums.EstadoReserva;
import com.geotour.api.exception.BadRequestException;
import com.geotour.api.exception.ConflictException;
import com.geotour.api.exception.ResourceNotFoundException;
import com.geotour.api.mapper.DtoMapper;
import com.geotour.api.repository.DestinoRepository;
import com.geotour.api.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinoService {

    private static final List<EstadoReserva> ESTADOS_ACTIVOS =
            List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);

    private static final int DURACION_POR_DEFECTO = 120;
    private static final int DURACION_MINIMA = 15;
    private static final int DURACION_MAXIMA = 1440;
    private static final int LONGITUD_RESUMEN = 500;

    private final DestinoRepository destinoRepository;
    private final ReservaRepository reservaRepository;
    private final DtoMapper dtoMapper;
    private final TiempoService tiempoService;
    private final ImageStorageService imageStorageService;

    public List<DestinoResponseDTO> listar(
            String nombre,
            String estadoMexico,
            String ciudadMunicipio,
            String categoria,
            Boolean activo
    ) {
        return destinoRepository.buscar(
                        normalizarFiltro(nombre),
                        normalizarFiltro(estadoMexico),
                        normalizarFiltro(ciudadMunicipio),
                        normalizarFiltro(categoria),
                        activo
                )
                .stream()
                .map(dtoMapper::toDestinoResponse)
                .toList();
    }

    public DestinoResponseDTO obtener(Long id) {
        return dtoMapper.toDestinoResponse(findById(id));
    }

    @Transactional
    public DestinoResponseDTO crear(DestinoDTO dto) {
        validarNombreUnico(dto.nombre(), null);

        Destino destino = Destino.builder().build();
        aplicarDto(destino, dto);
        return dtoMapper.toDestinoResponse(destinoRepository.save(destino));
    }

    @Transactional
    @CacheEvict(value = "clima", key = "#id")
    public DestinoResponseDTO actualizar(Long id, DestinoDTO dto) {
        Destino destino = findById(id);
        validarNombreUnico(dto.nombre(), destino.getNombre());
        aplicarDto(destino, dto);
        return dtoMapper.toDestinoResponse(destinoRepository.save(destino));
    }

    @Transactional
    @CacheEvict(value = "clima", key = "#id")
    public void eliminar(Long id) {
        Destino destino = findById(id);
        destinoRepository.delete(destino);
    }

    @Transactional
    public DestinoResponseDTO subirImagenes(Long id, MultipartFile[] archivos) {
        Destino destino = findById(id);
        List<String> nuevasUrls = imageStorageService.guardar(id, archivos);

        List<String> imagenes = new ArrayList<>(
                destino.getImagenes() == null ? List.of() : destino.getImagenes()
        );
        imagenes.addAll(nuevasUrls);
        destino.setImagenes(imagenes);

        if (destino.getImagenPrincipal() == null || destino.getImagenPrincipal().isBlank()) {
            destino.setImagenPrincipal(nuevasUrls.get(0));
        }

        return dtoMapper.toDestinoResponse(destinoRepository.save(destino));
    }

    public DisponibilidadResponseDTO obtenerDisponibilidad(Long destinoId, LocalDate fecha) {
        Destino destino = findById(destinoId);
        tiempoService.validarFechaReserva(fecha);
        List<LocalTime> horarios = tiempoService.parsearHorarios(destino.getHorariosDisponibles());

        List<HorarioDisponibleDTO> detalle = horarios.stream()
                .map(hora -> {
                    long reservados = reservaRepository.sumAsistentesPorHorario(
                            destino.getId(), fecha, hora, ESTADOS_ACTIVOS
                    );
                    int capacidad = destino.getCapacidadPorHorario();
                    long disponibles = Math.max(0, (long) capacidad - reservados);
                    return new HorarioDisponibleDTO(
                            hora,
                            capacidad,
                            (int) Math.min(reservados, Integer.MAX_VALUE),
                            (int) Math.min(disponibles, Integer.MAX_VALUE),
                            disponibles > 0
                    );
                })
                .toList();

        return new DisponibilidadResponseDTO(
                destino.getId(),
                destino.getNombre(),
                fecha,
                destino.getCapacidadPorHorario(),
                detalle
        );
    }

    private void aplicarDto(Destino destino, DestinoDTO dto) {
        String horarios = dto.horariosDisponibles() == null ? null : dto.horariosDisponibles().trim();
        tiempoService.parsearHorarios(horarios);

        List<String> imagenes = dto.imagenes() == null
                ? new ArrayList<>()
                : dto.imagenes().stream()
                .filter(url -> url != null && !url.isBlank())
                .distinct()
                .map(String::trim)
                .toList();

        destino.setNombre(dto.nombre().trim());
        destino.setEstadoMexico(dto.estadoMexico().trim());
        destino.setCiudadMunicipio(dto.ciudadMunicipio().trim());
        destino.setDescripcion(dto.descripcion().trim());
        destino.setDescripcionExperiencia(resumenExperiencia(
                dto.descripcionExperiencia(), dto.descripcion()
        ));
        destino.setDuracionMinutos(normalizarDuracion(dto.duracionMinutos()));
        destino.setCategoria(dto.categoria().trim());
        destino.setLatitud(dto.latitud());
        destino.setLongitud(dto.longitud());
        destino.setPrecioBasePorPersona(dto.precioBasePorPersona());
        destino.setCapacidadPorHorario(dto.capacidadPorHorario());
        destino.setHorariosDisponibles(horarios);
        destino.setImagenes(new ArrayList<>(imagenes));
        destino.setImagenPrincipal(dto.imagenPrincipal() == null || dto.imagenPrincipal().isBlank()
                ? (imagenes.isEmpty() ? null : imagenes.get(0))
                : dto.imagenPrincipal().trim());
        destino.setActivo(dto.activo() == null ? Boolean.TRUE : dto.activo());
    }

    private String resumenExperiencia(String descripcionExperiencia, String descripcion) {
        String fuente = descripcionExperiencia == null || descripcionExperiencia.isBlank()
                ? descripcion
                : descripcionExperiencia;
        if (fuente == null) {
            return "";
        }
        String texto = fuente.trim();
        return texto.length() <= LONGITUD_RESUMEN
                ? texto
                : texto.substring(0, LONGITUD_RESUMEN - 3).trim() + "...";
    }

    private Integer normalizarDuracion(Integer duracion) {
        if (duracion == null) {
            return DURACION_POR_DEFECTO;
        }
        if (duracion < DURACION_MINIMA || duracion > DURACION_MAXIMA) {
            throw new BadRequestException(
                    "La duracion de la experiencia debe estar entre " + DURACION_MINIMA
                            + " y " + DURACION_MAXIMA + " minutos"
            );
        }
        return duracion;
    }

    private void validarNombreUnico(String nombre, String nombreActual) {
        if (nombre.equalsIgnoreCase(nombreActual)) {
            return;
        }
        if (destinoRepository.existsByNombreIgnoreCase(nombre.trim())) {
            throw new ConflictException("Ya existe un destino con el nombre indicado");
        }
    }

    private Destino findById(Long id) {
        return destinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destino no encontrado con id " + id));
    }

    private String normalizarFiltro(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
