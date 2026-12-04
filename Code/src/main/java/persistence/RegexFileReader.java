package persistence;

import exceptions.FileFormatException;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class RegexFileReader {

    private RegexFileReader() {
    }

    public static String readRegex(File file) {
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line == null || line.isBlank()) throw new FileFormatException("El archivo .txt cargado está vacío");
            return line.strip();
        } catch (IOException e) {
            throw new FileFormatException("Error al leer el archivo .txt: " + e.getMessage(), e);
        }
    }
}
