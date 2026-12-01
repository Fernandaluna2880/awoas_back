package com.geotour.api.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "destinos",
        indexes = {
                @Index(name = "idx_destinos_nombre", columnList = "nombre"),
                @Index(name = "idx_destinos_estado", columnList = "estado_mexico"),
                @Index(name = "idx_destinos_categoria", columnList = "categoria")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Destino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "estado_mexico", nullable = false, length = 80)
    private String estadoMexico;

    @Column(name = "ciudad_municipio", nullable = false, length = 120)
    private String ciudadMunicipio;

    @Column(name = "descripcion", nullable = false, length = 2000)
    private String descripcion;

    @Column(name = "descripcion_experiencia", length = 500)
    private String descripcionExperiencia;

    @Column(name = "duracion_minutos", nullable = false)
    @Builder.Default
    private Integer duracionMinutos = 120;

    @Column(name = "categoria", nullable = false, length = 100)
    private String categoria;

    @Column(name = "latitud", nullable = false)
    private Double latitud;

    @Column(name = "longitud", nullable = false)
    private Double longitud;

    @Column(name = "precio_base", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioBasePorPersona;

    @Column(name = "capacidad_por_horario", nullable = false)
    private Integer capacidadPorHorario;

    @Column(name = "horarios_disponibles", nullable = false, length = 500)
    private String horariosDisponibles;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "destino_imagenes",
            joinColumns = @JoinColumn(name = "destino_id", foreignKey = @jakarta.persistence.ForeignKey(name = "fk_destino_imagenes"))
    )
    @Column(name = "imagen_url", nullable = false, length = 500)
    @OrderColumn(name = "imagen_orden")
    @Builder.Default
    private List<String> imagenes = new ArrayList<>();

    @Column(name = "imagen_principal", length = 500)
    private String imagenPrincipal;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;
}
