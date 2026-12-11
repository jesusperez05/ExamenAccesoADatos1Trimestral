package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.data.FileManager;
import org.example.models.Cita;
import org.example.models.Cliente;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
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
        List<Cliente> clientes = objectMapper.readValue(json, new TypeReference<List<Cliente>>() {
        });
        enlazarCitas(clientes);
        return clientes;
    }

    private void enlazarCitas(List<Cliente> clientes) {
        for (Cliente cliente : clientes) {
            for (Cita cita : cliente.getCitas()) {
                cita.setCliente(cliente);
            }
        }
    }

    /**
     * Guarda en un fichero de texto la agenda de un día: las citas de esa fecha
     * ordenadas por nombre de cliente, con el nombre y el motivo de cada una.
     * Si ese día no hay citas, el fichero también se genera e indica que no hay ninguna.
     *
     * @param clientes clientes con sus citas.
     * @param fecha    día de la agenda.
     * @param destino  ruta del fichero que se genera.
     */
    public void generarAgenda(List<Cliente> clientes, LocalDate fecha, Path destino) {
        List<Cita> citasDelDia = buscarCitasDelDia(clientes, fecha);
        fileManager.escribirLineas(destino, construirAgenda(fecha, citasDelDia));
    }

    private List<Cita> buscarCitasDelDia(List<Cliente> clientes, LocalDate fecha) {
        List<Cita> citasDelDia = new ArrayList<>();
        for (Cliente cliente : clientes) {
            for (Cita cita : cliente.getCitas()) {
                if (cita.getFecha().equals(fecha)) {
                    citasDelDia.add(cita);
                }
            }
        }
        citasDelDia.sort((cita1, cita2) -> cita1.getCliente().getNombre().compareTo(cita2.getCliente().getNombre()));
        return citasDelDia;
    }

    private List<String> construirAgenda(LocalDate fecha, List<Cita> citas) {
        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("=====================");
        if (citas.isEmpty()) {
            lineas.add("No hay citas para este día.");
        }
        for (Cita cita : citas) {
            lineas.add(cita.getCliente().getNombre() + " - " + cita.getMotivo());
        }
        lineas.add("");
        lineas.add("Total de citas: " + citas.size());
        return lineas;
    }
}
