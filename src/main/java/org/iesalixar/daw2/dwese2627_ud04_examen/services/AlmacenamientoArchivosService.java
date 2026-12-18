package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class AlmacenamientoArchivosService {

    private static final Logger logger = LoggerFactory.getLogger(AlmacenamientoArchivosService.class);

    @Value("${app.upload-root}")
    private String rutaSubidas;

    private static final String CARPETA_SUBIDAS = "uploads";

    public String guardarArchivo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            logger.warn("Intento de guardar un archivo nulo o vacío.");
            return null;
        }
        try {

            String fileExtension = switch (file.getContentType() == null ? "" : file.getContentType()) {
                case "image/jpeg" -> "jpg";
                case "image/png" -> "png";
                case "image/gif" -> "gif";
                case "image/webp" -> "webp";
                default -> throw new IllegalArgumentException("Tipo de imagen no permitido");
            };

            String uniqueFileName = UUID.randomUUID().toString();
            if (!fileExtension.isBlank()) {
                uniqueFileName += "." + fileExtension;
            }

            Path uploadsDir = Paths.get(rutaSubidas).resolve(CARPETA_SUBIDAS);

            Files.createDirectories(uploadsDir);

            Path filePath = uploadsDir.resolve(uniqueFileName);

            Files.write(filePath, file.getBytes());
            logger.info("Archivo {} guardado con éxito en {}", uniqueFileName, filePath);

            return "/uploads/" + uniqueFileName;
        } catch (IOException e) {
            logger.error("Error al guardar el archivo: {}", e.getMessage(), e);
            return null;
        }
    }

    public void eliminarArchivo(String filePathOrWebPath) {
        if (filePathOrWebPath == null || filePathOrWebPath.isBlank()) {
            logger.warn("Se ha intentado eliminar un archivo con nombre/ruta vacío.");
            return;
        }

        try {

            String fileName = normalizarNombreArchivo(filePathOrWebPath);

            Path uploadsDir = Paths.get(rutaSubidas).resolve(CARPETA_SUBIDAS);
            Path filePath = uploadsDir.resolve(fileName);

            Files.deleteIfExists(filePath);
            logger.info("Archivo {} eliminado con éxito ({})", fileName, filePath);
        } catch (IOException e) {
            logger.error("Error al eliminar el archivo {}: {}", filePathOrWebPath, e.getMessage(), e);
        }
    }

    private String obtenerExtension(String fileName) {
        if (fileName != null) {
            int lastDot = fileName.lastIndexOf('.');
            if (lastDot > 0 && lastDot < fileName.length() - 1) {
                return fileName.substring(lastDot + 1);
            }
        }
        return "";
    }

    private String normalizarNombreArchivo(String filePathOrWebPath) {
        String value = filePathOrWebPath.trim();

        if (value.startsWith("/uploads/")) {
            value = value.substring("/uploads/".length());
        }

        int lastSlash = value.lastIndexOf('/');
        if (lastSlash >= 0 && lastSlash < value.length() - 1) {
            value = value.substring(lastSlash + 1);
        }

        return value;
    }
}
