package com.geotour.api.service;

import com.geotour.api.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageService {

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "webp");
    private static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;

    @Value("${app.uploads.dir:./uploads/destinos}")
    private String directorioUploads;

    @Value("${app.uploads.public-path:/uploads/destinos}")
    private String rutaPublica;

    public List<String> guardar(Long destinoId, MultipartFile[] archivos) {
        if (archivos == null || archivos.length == 0) {
            throw new BadRequestException("Debe enviar al menos una imagen");
        }

        Path destinoDirectorio = Paths.get(directorioUploads).toAbsolutePath().normalize();

        try {
            Files.createDirectories(destinoDirectorio);
        } catch (IOException exception) {
            throw new IllegalStateException("No fue posible crear el directorio de imagenes", exception);
        }

        List<String> urls = new ArrayList<>();

        for (MultipartFile archivo : archivos) {
            if (archivo == null || archivo.isEmpty()) {
                throw new BadRequestException("Uno de los archivos enviados esta vacio");
            }
            if (archivo.getSize() > TAMANO_MAXIMO_BYTES) {
                throw new BadRequestException("Cada imagen debe pesar como maximo 5 MB");
            }

            String extension = obtenerExtension(archivo.getOriginalFilename());
            String nombreOriginal = Paths.get(archivo.getOriginalFilename() == null ? "imagen" : archivo.getOriginalFilename())
                    .getFileName()
                    .toString()
                    .replaceAll("[^a-zA-Z0-9._-]", "_");
            String nombreGuardado = "destino-" + destinoId + "-" + UUID.randomUUID() + "-" + nombreOriginal;
            Path rutaArchivo = destinoDirectorio.resolve(nombreGuardado).normalize();

            if (!rutaArchivo.startsWith(destinoDirectorio)) {
                throw new BadRequestException("El nombre del archivo no es valido");
            }

            try {
                Files.copy(archivo.getInputStream(), rutaArchivo, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException exception) {
                throw new IllegalStateException("No fue posible guardar la imagen " + nombreOriginal, exception);
            }

            urls.add(rutaPublica + "/" + nombreGuardado);
        }

        return urls;
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) {
            throw new BadRequestException("Las imagenes deben tener una extension valida");
        }

        String extension = nombreArchivo.substring(nombreArchivo.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new BadRequestException("Formato de imagen no permitido; use jpg, jpeg, png o webp");
        }
        return extension;
    }
}
