package com.geotour.api.config;

import com.geotour.api.entity.Destino;
import com.geotour.api.entity.Rol;
import com.geotour.api.entity.Usuario;
import com.geotour.api.entity.enums.ERol;
import com.geotour.api.repository.DestinoRepository;
import com.geotour.api.repository.RolRepository;
import com.geotour.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final DestinoRepository destinoRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.email:admin@geotour.mx}")
    private String adminEmail;

    @Value("${app.seed.admin.password:Admin123!}")
    private String adminPassword;

    @Value("${app.seed.user.email:usuario@geotour.mx}")
    private String userEmail;

    @Value("${app.seed.user.password:User123!}")
    private String userPassword;

    @Override
    @Transactional
    public void run(String... args) {
        Rol rolAdmin = obtenerOCrearRol(ERol.ROLE_ADMIN);
        Rol rolUser = obtenerOCrearRol(ERol.ROLE_USER);

        crearUsuarioSiFalta("Administrador GeoTour", adminEmail, "5551000001", adminPassword, rolAdmin);
        crearUsuarioSiFalta("Usuario Demo", userEmail, "5551000002", userPassword, rolUser);

        seedDestinos();
        log.info("Sembrado de datos completado: 2 usuarios y {} destinos", DESTINOS.size());
    }

    private Rol obtenerOCrearRol(ERol nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder().nombre(nombre).build()));
    }

    private void crearUsuarioSiFalta(String nombre, String email, String telefono, String password, Rol rol) {
        String normalizado = email.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(normalizado)) {
            return;
        }
        usuarioRepository.save(Usuario.builder()
                .nombreCompleto(nombre)
                .email(normalizado)
                .telefono(telefono)
                .password(passwordEncoder.encode(password))
                .rol(rol)
                .twoFactorEnabled(false)
                .build());
    }

    private void seedDestinos() {
        for (DestinoSemilla item : DESTINOS) {
            if (destinoRepository.existsByNombreIgnoreCase(item.nombre())) {
                continue;
            }
            destinoRepository.save(Destino.builder()
                    .nombre(item.nombre())
                    .estadoMexico(item.estadoMexico())
                    .ciudadMunicipio(item.ciudadMunicipio())
                    .descripcion(item.descripcion())
                    .descripcionExperiencia(item.descripcionExperiencia())
                    .duracionMinutos(item.duracionMinutos())
                    .categoria(item.categoria())
                    .latitud(item.latitud())
                    .longitud(item.longitud())
                    .precioBasePorPersona(item.precio())
                    .capacidadPorHorario(item.capacidad())
                    .horariosDisponibles(item.horarios())
                    .imagenes(new java.util.ArrayList<>(List.of(item.imagen())))
                    .imagenPrincipal(item.imagen())
                    .activo(true)
                    .build());
        }
    }

    private record DestinoSemilla(
            String nombre,
            String estadoMexico,
            String ciudadMunicipio,
            String descripcion,
            String categoria,
            Double latitud,
            Double longitud,
            BigDecimal precio,
            Integer capacidad,
            String horarios,
            String imagen,
            String descripcionExperiencia,
            Integer duracionMinutos
    ) {
    }

    private static final List<DestinoSemilla> DESTINOS = List.of(
            new DestinoSemilla(
                    "Chichen Itza", "Yucatan", "Valladolid",
                    "Zona arqueologica maya y una de las siete maravillas del mundo moderno.",
                    "Arqueologia", 20.6829, -88.5678, new BigDecimal("850.00"), 30,
                    "08:00,10:00,12:00,15:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a7/Chichen-itza_pyramid_of_kukulcan.jpg/640px-Chichen-itza_pyramid_of_kukulcan.jpg",
                    "Recorrido guiado por la Piramide de Kukulcan, el Gran Juego de Pelota y el observatorio, con tiempo para fotografias.",
                    180
            ),
            new DestinoSemilla(
                    "Teotihuacan", "Estado de Mexico", "San Juan Teotihuacan",
                    "Ciudad prehispanica conocida por la Piramide del Sol y la Avenida de los Muertos.",
                    "Arqueologia", 19.6925, -98.8439, new BigDecimal("650.00"), 40,
                    "09:00,11:00,13:00,16:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/4/43/Teotihuacan_-_Pir%C3%A1mide_del_Sol.jpg/640px-Teotihuacan_-_Pir%C3%A1mide_del_Sol.jpg",
                    "Caminata por la Avenida de los Muertos y las piramides del Sol y la Luna con guia certificado.",
                    150
            ),
            new DestinoSemilla(
                    "Palenque", "Chiapas", "Palenque",
                    "Ciudad maya rodeada de selva, declarada Patrimonio de la Humanidad.",
                    "Arqueologia", 17.4844, -91.8399, new BigDecimal("720.00"), 25,
                    "08:00,10:00,14:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3b/Palenque_Templo_de_las_Inscripciones.jpg/640px-Palenque_Templo_de_las_Inscripciones.jpg",
                    "Recorrido por el Templo de las Inscripciones y el Palacio entre selva y cascadas.",
                    120
            ),
            new DestinoSemilla(
                    "Barrancas del Cobre", "Chihuahua", "Creel",
                    "Sistema de cañones más grande del mundo, ideal para turismo de aventura.",
                    "Naturaleza", 27.7439, -107.6375, new BigDecimal("1250.00"), 20,
                    "07:00,09:00,13:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9e/Barrancas_del_Cobre.jpg/640px-Barrancas_del_Cobre.jpg",
                    "Paseo en tren turistico por cañones, miradores y cascadas con paradas para fotografias.",
                    240
            ),
            new DestinoSemilla(
                    "Cancun", "Quintana Roo", "Cancun",
                    "Destino de playa con aguas turquesas, hoteles y actividades acuaticas.",
                    "Playas", 21.1619, -86.8515, new BigDecimal("1800.00"), 50,
                    "08:00,10:00,12:00,14:00,16:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/2/20/Cancun_beach.jpg/640px-Cancun_beach.jpg",
                    "Paseo en lancha por la laguna y el arrecife con parada para nadar y observar vida marina.",
                    180
            ),
            new DestinoSemilla(
                    "Oaxaca", "Oaxaca", "Oaxaca de Juarez",
                    "Ciudad colonial reconocida por su gastronomia, artesania y el Monte Alban.",
                    "Cultura", 17.0732, -96.7266, new BigDecimal("950.00"), 35,
                    "09:00,11:00,15:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6b/Oaxaca_city_center.jpg/640px-Oaxaca_city_center.jpg",
                    "Tour por el centro historico, el Mercado 20 de Noviembre y el Templo de Santo Domingo.",
                    150
            ),
            new DestinoSemilla(
                    "Museo Nacional de Antropología", "Ciudad de México", "Miguel Hidalgo",
                    "Museo dedicado a las culturas prehispanicas de Mexico y su patrimonio arqueologico.",
                    "Museos", 19.4262, -99.1864, new BigDecimal("450.00"), 25,
                    "09:00,11:00,14:00,16:00",
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Museo_Nacional_de_Antropolog%C3%ADa_%28M%C3%A9xico%29.jpg/640px-Museo_Nacional_de_Antropolog%C3%ADa_%28M%C3%A9xico%29.jpg",
                    "Tour guiado por las salas maya, mexica y olmeca con explicacion de las piezas mas representativas.",
                    120
            )
    );
}
