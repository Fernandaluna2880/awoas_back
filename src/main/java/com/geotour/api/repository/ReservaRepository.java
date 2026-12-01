package com.geotour.api.repository;

import com.geotour.api.entity.Reserva;
import com.geotour.api.entity.enums.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuario_EmailIgnoreCaseOrderByFechaReservaDescHoraInicioDesc(String email);

    List<Reserva> findAllByOrderByFechaReservaDescHoraInicioDesc();

    boolean existsByDestino_Id(Long destinoId);

    boolean existsByCodigoReservaIgnoreCase(String codigoReserva);

    Optional<Reserva> findByCodigoReservaIgnoreCase(String codigoReserva);

    @Query("""
            SELECT COALESCE(SUM(r.numeroAsistentes), 0)
            FROM Reserva r
            WHERE r.destino.id = :destinoId
              AND r.fechaReserva = :fecha
              AND r.horaInicio = :horaInicio
              AND r.estado IN :estadosActivos
            """)
    long sumAsistentesPorHorario(
            @Param("destinoId") Long destinoId,
            @Param("fecha") LocalDate fecha,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("estadosActivos") Collection<EstadoReserva> estadosActivos
    );

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.usuario.id = :usuarioId
              AND r.fechaReserva = :fecha
              AND r.estado IN :estadosActivos
            ORDER BY r.horaInicio ASC
            """)
    List<Reserva> findActivasPorUsuarioYFecha(
            @Param("usuarioId") Long usuarioId,
            @Param("fecha") LocalDate fecha,
            @Param("estadosActivos") Collection<EstadoReserva> estadosActivos
    );

    @Query(value = """
            SELECT r.* FROM reservas r
            WHERE (CAST(:usuarioId AS bigint) IS NULL OR r.usuario_id = CAST(:usuarioId AS bigint))
              AND (CAST(:destinoId AS bigint) IS NULL OR r.destino_id = CAST(:destinoId AS bigint))
              AND (CAST(:estado AS text) IS NULL OR r.estado = CAST(:estado AS text))
              AND (CAST(:fechaDesde AS date) IS NULL OR r.fecha_reserva >= CAST(:fechaDesde AS date))
              AND (CAST(:fechaHasta AS date) IS NULL OR r.fecha_reserva <= CAST(:fechaHasta AS date))
              AND (CAST(:codigoReserva AS text) IS NULL OR LOWER(r.codigo_reserva) LIKE LOWER(CONCAT('%', CAST(:codigoReserva AS text), '%')))
            ORDER BY r.fecha_reserva DESC, r.hora_inicio DESC, r.id DESC
            """, nativeQuery = true)
    List<Reserva> buscar(
            @Param("usuarioId") Long usuarioId,
            @Param("destinoId") Long destinoId,
            @Param("estado") String estado,
            @Param("fechaDesde") LocalDate fechaDesde,
            @Param("fechaHasta") LocalDate fechaHasta,
            @Param("codigoReserva") String codigoReserva
    );

    @Query(value = """
            SELECT r.* FROM reservas r
            WHERE r.usuario_id = CAST(:usuarioId AS bigint)
              AND (CAST(:estado AS text) IS NULL OR r.estado = CAST(:estado AS text))
              AND (CAST(:fechaDesde AS date) IS NULL OR r.fecha_reserva >= CAST(:fechaDesde AS date))
              AND (CAST(:fechaHasta AS date) IS NULL OR r.fecha_reserva <= CAST(:fechaHasta AS date))
            ORDER BY r.fecha_reserva DESC, r.hora_inicio DESC, r.id DESC
            """, nativeQuery = true)
    List<Reserva> buscarMisReservas(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") String estado,
            @Param("fechaDesde") LocalDate fechaDesde,
            @Param("fechaHasta") LocalDate fechaHasta
    );
}
