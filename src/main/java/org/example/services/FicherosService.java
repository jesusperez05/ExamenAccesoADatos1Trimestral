package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.data.FileManager;
import org.example.models.Cliente;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;

/**
 * Servicio de ficheros: convierte los ficheros de la aplicación en objetos del dominio y viceversa.
 */
@RequiredArgsConstructor
public class FicherosService {

    private final FileManager fileManager;
    private final ObjectMapper objectMapper;

    /**
     * Lee el fichero JSON de clientes y lo convierte en una lista de clientes con sus citas.
     *
     * @param ruta ruta del fichero JSON.
     * @return lista de clientes leídos; vacía si el fichero no contiene ninguno.
     */
    public List<Cliente> leerClientes(Path ruta) {
        String json = fileManager.leerTexto(ruta);
        return objectMapper.readValue(json, new TypeReference<List<Cliente>>() {
        });
    }
}
