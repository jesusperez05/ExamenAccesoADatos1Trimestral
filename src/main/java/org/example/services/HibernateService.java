package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.models.Cliente;
import org.example.repository.ClienteRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;

/**
 * Casos de uso con Hibernate. Es el único responsable de abrir, confirmar o cancelar las transacciones.
 */
@RequiredArgsConstructor
public class HibernateService {

    private final SessionFactory sessionFactory;
    private final ClienteRepository clienteRepository;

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
}
