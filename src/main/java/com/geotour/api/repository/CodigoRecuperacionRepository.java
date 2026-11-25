package com.geotour.api.repository;

import com.geotour.api.entity.CodigoRecuperacion2FA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion2FA, Long> {

    List<CodigoRecuperacion2FA> findByUsuario_IdAndUsadoFalse(Long usuarioId);

    void deleteAllByUsuario_Id(Long usuarioId);
}
