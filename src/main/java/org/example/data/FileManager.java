package org.example.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Lee y escribe ficheros de texto con la API {@link Files}.
 */
public class FileManager {

    /**
     * Lee el contenido completo de un fichero de texto.
     *
     * @param ruta ruta del fichero.
     * @return contenido del fichero.
     * @throws UncheckedIOException si no se puede leer.
     */
    public String leerTexto(Path ruta) {
        try {
            return Files.readString(ruta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el fichero " + ruta, e);
        }
    }

    /**
     * Escribe una lista de líneas en un fichero, sustituyendo su contenido si ya existía.
     *
     * @param ruta   ruta del fichero.
     * @param lineas líneas a escribir.
     * @throws UncheckedIOException si no se puede escribir.
     */
    public void escribirLineas(Path ruta, List<String> lineas) {
        try {
            Files.write(ruta, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir el fichero " + ruta, e);
        }
    }
}
