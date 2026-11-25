package com.geotour.api.repository;

import com.geotour.api.entity.Destino;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DestinoRepository extends JpaRepository<Destino, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    @Query(value = """
            SELECT d.* FROM destinos d
            WHERE (CAST(:nombre AS text) IS NULL OR LOWER(d.nombre) LIKE LOWER(CONCAT('%', CAST(:nombre AS text), '%')))
              AND (CAST(:estadoMexico AS text) IS NULL OR LOWER(d.estado_mexico) = LOWER(CAST(:estadoMexico AS text)))
              AND (CAST(:ciudadMunicipio AS text) IS NULL OR LOWER(d.ciudad_municipio) = LOWER(CAST(:ciudadMunicipio AS text)))
              AND (CAST(:categoria AS text) IS NULL OR LOWER(d.categoria) = LOWER(CAST(:categoria AS text)))
              AND (CAST(:activo AS boolean) IS NULL OR d.activo = CAST(:activo AS boolean))
            ORDER BY d.nombre ASC
            """, nativeQuery = true)
    List<Destino> buscar(
            @Param("nombre") String nombre,
            @Param("estadoMexico") String estadoMexico,
            @Param("ciudadMunicipio") String ciudadMunicipio,
            @Param("categoria") String categoria,
            @Param("activo") Boolean activo
    );
}
