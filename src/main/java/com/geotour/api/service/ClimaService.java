package com.geotour.api.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.geotour.api.dto.ClimaResponseDTO;
import com.geotour.api.entity.Destino;
import com.geotour.api.exception.IntegrationException;
import com.geotour.api.exception.ResourceNotFoundException;
import com.geotour.api.repository.DestinoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClimaService {

    private final DestinoRepository destinoRepository;
    private final WebClient openWeatherWebClient;

    @Value("${app.openweather.api-key}")
    private String apiKey;

    @Cacheable(value = "clima", key = "#destinoId")
    public ClimaResponseDTO obtenerClima(Long destinoId) {
        Destino destino = destinoRepository.findById(destinoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destino no encontrado con id " + destinoId
                ));

        if (apiKey == null || apiKey.isBlank()) {
            return obtenerClimaOpenMeteo(destino);
        }

        OpenWeatherPayload payload;

        try {
            payload = openWeatherWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("lat", destino.getLatitud())
                            .queryParam("lon", destino.getLongitud())
                            .queryParam("appid", apiKey)
                            .queryParam("units", "metric")
                            .queryParam("lang", "es")
                            .build()
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(
                            status -> status.isError(),
                            response -> response.releaseBody()
                                    .then(Mono.error(new IntegrationException(
                                            "El servicio de clima no esta disponible en este momento"
                                    )))
                    )
                    .bodyToMono(OpenWeatherPayload.class)
                    .block(Duration.ofSeconds(10));
        } catch (IntegrationException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new IntegrationException(
                    "No fue posible consultar el servicio de clima",
                    exception
            );
        }

        if (payload == null || payload.main() == null) {
            throw new IntegrationException("Respuesta invalida del servicio de clima");
        }

        String descripcion = "Sin descripcion disponible";
        String icono = null;

        if (payload.weather() != null && !payload.weather().isEmpty()) {
            OpenWeatherPayload.Weather clima = payload.weather().get(0);
            if (clima.description() != null && !clima.description().isBlank()) {
                descripcion = clima.description();
            }
            icono = clima.icon();
        }

        double velocidadViento = payload.wind() == null ? 0.0 : payload.wind().speed();

        return new ClimaResponseDTO(
                destino.getId(),
                destino.getNombre(),
                destino.getCiudadMunicipio() + ", " + destino.getEstadoMexico(),
                redondear(payload.main().temp()),
                redondear(payload.main().feelsLike()),
                payload.main().humidity(),
                redondear(velocidadViento),
                descripcion,
                icono,
                Instant.now()
        );
    }

    /** Fuente gratuita usada cuando no hay API key de OpenWeatherMap configurada. */
    private ClimaResponseDTO obtenerClimaOpenMeteo(Destino destino) {
        OpenMeteoPayload payload;

        try {
            String url = "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=" + destino.getLatitud()
                    + "&longitude=" + destino.getLongitud()
                    + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code"
                    + "&timezone=auto";

            payload = openWeatherWebClient.get()
                    .uri(URI.create(url))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(
                            status -> status.isError(),
                            response -> response.releaseBody()
                                    .then(Mono.error(new IntegrationException(
                                            "El servicio de clima no esta disponible en este momento"
                                    )))
                    )
                    .bodyToMono(OpenMeteoPayload.class)
                    .block(Duration.ofSeconds(10));
        } catch (IntegrationException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new IntegrationException(
                    "No fue posible consultar el servicio de clima",
                    exception
            );
        }

        if (payload == null || payload.current() == null) {
            throw new IntegrationException("Respuesta invalida del servicio de clima");
        }

        OpenMeteoPayload.Current actual = payload.current();

        return new ClimaResponseDTO(
                destino.getId(),
                destino.getNombre(),
                destino.getCiudadMunicipio() + ", " + destino.getEstadoMexico(),
                redondear(actual.temperatura()),
                redondear(actual.sensacionTermica()),
                actual.humedad(),
                redondear(actual.velocidadVientoKmH() / 3.6),
                describirCodigo(actual.codigoClima()),
                iconoPorCodigo(actual.codigoClima()),
                Instant.now()
        );
    }

    private String describirCodigo(int codigo) {
        return switch (codigo) {
            case 0 -> "despejado";
            case 1, 2 -> "parcialmente nublado";
            case 3 -> "nublado";
            case 45, 48 -> "niebla";
            case 51, 53, 55, 56, 57 -> "llovizna";
            case 61, 63, 65, 66, 67, 80, 81, 82 -> "lluvia";
            case 71, 73, 75, 77, 85, 86 -> "nieve";
            case 95, 96, 99 -> "tormenta";
            default -> "condiciones variables";
        };
    }

    private String iconoPorCodigo(int codigo) {
        if (codigo == 0 || codigo == 1) return "01d";
        if (codigo == 2) return "02d";
        if (codigo == 3) return "03d";
        if (codigo == 45 || codigo == 48) return "50d";
        if (codigo >= 51 && codigo <= 57) return "09d";
        if (codigo >= 61 && codigo <= 67) return "10d";
        if (codigo >= 71 && codigo <= 77) return "13d";
        if (codigo >= 80 && codigo <= 82) return "10d";
        if (codigo >= 85 && codigo <= 86) return "13d";
        if (codigo >= 95) return "11d";
        return "03d";
    }

    private double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenMeteoPayload(Current current) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        record Current(
                @JsonProperty("temperature_2m") double temperatura,
                @JsonProperty("apparent_temperature") double sensacionTermica,
                @JsonProperty("relative_humidity_2m") int humedad,
                @JsonProperty("wind_speed_10m") double velocidadVientoKmH,
                @JsonProperty("weather_code") int codigoClima
        ) {
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenWeatherPayload(
            Main main,
            List<Weather> weather,
            Wind wind
    ) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        record Main(
                double temp,
                @JsonProperty("feels_like") double feelsLike,
                int humidity
        ) {
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        record Weather(
                String description,
                String icon
        ) {
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        record Wind(
                double speed
        ) {
        }
    }
}
