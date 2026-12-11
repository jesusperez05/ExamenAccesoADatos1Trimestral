package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repository.CitaRepository;
import org.example.repository.ClienteRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Casos de uso con Hibernate. Es el único responsable de abrir, confirmar o cancelar las transacciones.
 */
@RequiredArgsConstructor
public class HibernateService {

    private final SessionFactory sessionFactory;
    private final ClienteRepository clienteRepository;
    private final CitaRepository citaRepository;

    /**
     * Guarda un cliente nuevo junto con sus citas en una sola transacción.
     *
     * @param cliente cliente nuevo con sus citas.
     * @return el cliente guardado, ya con su id.
     */
    public Cliente guardarClienteConCitas(Cliente cliente) {
        Transaction transaccion = sessionFactory.getCurrentSession().beginTransaction();
        try {
            Cliente guardado = clienteRepository.guardar(cliente);
            transaccion.commit();
            return guardado;
        } catch (RuntimeException e) {
            transaccion.rollback();
            throw e;
        }
    }

    /**
     * Busca la ficha completa de un cliente: sus datos y todas sus citas.
     *
     * @param clienteId id del cliente.
     * @return el cliente con sus citas, o vacío si no existe.
     */
    public Optional<Cliente> buscarFichaCompleta(Integer clienteId) {
        Transaction transaccion = sessionFactory.getCurrentSession().beginTransaction();
        try {
            Optional<Cliente> cliente = clienteRepository.buscarConCitas(clienteId);
            transaccion.commit();
            return cliente;
        } catch (RuntimeException e) {
            transaccion.rollback();
            throw e;
        }
    }

    /**
     * Pasa una cita de su cliente actual a otro cliente, conservando su fecha, motivo e importe.
     *
     * @param citaId           id de la cita que se mueve.
     * @param clienteDestinoId id del cliente que recibe la cita.
     * @return {@code true} si se movió; {@code false} si no existe la cita o el cliente destino.
     */
    public Boolean moverCita(Integer citaId, Integer clienteDestinoId) {
        Transaction transaccion = sessionFactory.getCurrentSession().beginTransaction();
        try {
            Optional<Cita> cita = citaRepository.buscarPorId(citaId);
            Optional<Cliente> clienteDestino = clienteRepository.buscarPorId(clienteDestinoId);
            Boolean existenAmbos = cita.isPresent() && clienteDestino.isPresent();
            if (existenAmbos) {
                Cita citaAMover = cita.get();
                citaAMover.getCliente().getCitas().remove(citaAMover);
                clienteDestino.get().agregarCita(citaAMover);
                transaccion.commit();
            } else {
                transaccion.rollback();
            }
            return existenAmbos;
        } catch (RuntimeException e) {
            transaccion.rollback();
            throw e;
        }
    }

    /**
     * Lista las citas cuyo importe supera el indicado, ordenadas de mayor a menor importe,
     * con su cliente cargado para poder mostrar su nombre y su persona de contacto.
     *
     * @param importeMinimo importe que deben superar las citas.
     * @return citas encontradas; vacía si no hay ninguna.
     */
    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        Transaction transaccion = sessionFactory.getCurrentSession().beginTransaction();
        try {
            List<Cita> citas = citaRepository.buscarConImporteMayorQue(importeMinimo);
            transaccion.commit();
            return citas;
        } catch (RuntimeException e) {
            transaccion.rollback();
            throw e;
        }
    }
}
