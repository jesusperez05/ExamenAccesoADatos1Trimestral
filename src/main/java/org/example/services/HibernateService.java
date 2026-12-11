package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.models.Cliente;
import org.example.repository.ClienteRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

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
}
