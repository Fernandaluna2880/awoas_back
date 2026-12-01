package com.geotour.api.entity;

import com.geotour.api.entity.enums.EstadoReserva;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
        name = "reservas",
        uniqueConstraints = @UniqueConstraint(name = "uk_reservas_codigo", columnNames = "codigo_reserva"),
        indexes = {
                @Index(name = "idx_reservas_usuario", columnList = "usuario_id"),
                @Index(name = "idx_reservas_destino_fecha", columnList = "destino_id, fecha_reserva"),
                @Index(name = "idx_reservas_codigo", columnList = "codigo_reserva")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_reserva", nullable = false, length = 30)
    private String codigoReserva;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "usuario_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_reservas_usuario")
    )
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "destino_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_reservas_destino")
    )
    private Destino destino;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDate fechaReserva;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "numero_asistentes", nullable = false)
    private Integer numeroAsistentes;

    @Column(name = "precio_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioTotal;

    @Column(name = "monto_reembolso", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal montoReembolso = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "notas_especiales", length = 1000)
    private String notasEspeciales;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    @Builder.Default
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    void asignarAuditoria() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
        if (codigoReserva == null || codigoReserva.isBlank()) {
            codigoReserva = "GT-MX-" + fechaCreacion.getYear() + "-" + String.format("%04d", id == null ? 0 : id);
        }
    }
}
