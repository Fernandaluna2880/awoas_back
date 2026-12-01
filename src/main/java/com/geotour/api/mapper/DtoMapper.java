package com.geotour.api.mapper;

import com.geotour.api.dto.DestinoResponseDTO;
import com.geotour.api.dto.ReservaResponseDTO;
import com.geotour.api.dto.ResenaResponseDTO;
import com.geotour.api.dto.UsuarioResponseDTO;
import com.geotour.api.entity.Destino;
import com.geotour.api.entity.Reserva;
import com.geotour.api.entity.Resena;
import com.geotour.api.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DtoMapper {

    public DestinoResponseDTO toDestinoResponse(Destino destino) {
        List<String> imagenes = destino.getImagenes() == null
                ? List.of()
                : new ArrayList<>(destino.getImagenes());

        return new DestinoResponseDTO(
                destino.getId(),
                destino.getNombre(),
                destino.getEstadoMexico(),
                destino.getCiudadMunicipio(),
                destino.getDescripcion(),
                destino.getDescripcionExperiencia(),
                destino.getDuracionMinutos(),
                destino.getCategoria(),
                destino.getLatitud(),
                destino.getLongitud(),
                destino.getPrecioBasePorPersona(),
                destino.getCapacidadPorHorario(),
                destino.getHorariosDisponibles(),
                imagenes,
                destino.getImagenPrincipal(),
                destino.getActivo()
        );
    }

    public ReservaResponseDTO toReservaResponse(Reserva reserva) {
        return new ReservaResponseDTO(
                reserva.getId(),
                reserva.getCodigoReserva(),
                reserva.getUsuario().getId(),
                reserva.getUsuario().getEmail(),
                reserva.getUsuario().getNombreCompleto(),
                reserva.getDestino().getId(),
                reserva.getDestino().getNombre(),
                reserva.getDestino().getDescripcionExperiencia(),
                reserva.getDestino().getDuracionMinutos(),
                reserva.getFechaReserva(),
                reserva.getHoraInicio(),
                reserva.getNumeroAsistentes(),
                reserva.getPrecioTotal(),
                reserva.getMontoReembolso(),
                reserva.getNotasEspeciales(),
                reserva.getEstado().name(),
                reserva.getFechaCreacion()
        );
    }

    public ResenaResponseDTO toResenaResponse(Resena resena) {
        return new ResenaResponseDTO(
                resena.getId(),
                resena.getDestino().getId(),
                resena.getDestino().getNombre(),
                resena.getUsuario().getId(),
                resena.getUsuario().getNombreCompleto(),
                resena.getCalificacion(),
                resena.getComentario(),
                resena.getFechaCreacion()
        );
    }

    public UsuarioResponseDTO toUsuarioResponse(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol().getNombre().name(),
                usuario.isTwoFactorEnabled()
        );
    }
}
