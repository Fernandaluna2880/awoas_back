package com.geotour.api.service;

import com.geotour.api.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

@Component
public class TiempoService {

    public static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    public LocalDate hoyEnMexico() {
        return LocalDate.now(ZONA_MEXICO);
    }

    public void validarFechaReserva(LocalDate fecha) {
        if (fecha == null) {
            throw new BadRequestException("La fecha de la reserva es obligatoria");
        }
        if (fecha.isBefore(hoyEnMexico())) {
            throw new BadRequestException("La fecha de la reserva no puede ser anterior a hoy en hora de Mexico");
        }
    }

    public List<LocalTime> parsearHorarios(String horarios) {
        if (horarios == null || horarios.isBlank()) {
            throw new BadRequestException("El destino no tiene horarios disponibles configurados");
        }

        try {
            List<LocalTime> resultado = Arrays.stream(horarios.split(","))
                    .map(String::trim)
                    .filter(hora -> !hora.isEmpty())
                    .map(LocalTime::parse)
                    .distinct()
                    .sorted()
                    .toList();

            if (resultado.isEmpty()) {
                throw new BadRequestException("El destino no tiene horarios disponibles configurados");
            }
            return resultado;
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("El formato de horarios del destino no es valido; use HH:mm");
        }
    }

    public void validarHoraInicio(LocalTime horaInicio, List<LocalTime> horarios) {
        if (horaInicio == null || !horarios.contains(horaInicio)) {
            throw new BadRequestException("La hora de inicio no esta dentro de los horarios disponibles del destino");
        }
    }
}
