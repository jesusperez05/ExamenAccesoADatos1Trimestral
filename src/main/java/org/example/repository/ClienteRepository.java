package org.example.repository;

import lombok.RequiredArgsConstructor;
import org.example.models.Cliente;
import org.hibernate.SessionFactory;

/**
 * Repositorio de clientes con Hibernate. Usa la sesión actual del hilo y no gestiona transacciones.
 */
@RequiredArgsConstructor
public class ClienteRepository implements Repository<Cliente, Integer> {

    private final SessionFactory sessionFactory;

    /**
     * Guarda un cliente nuevo; sus citas se guardan en cascada.
     *
     * @param cliente cliente que se guarda.
     * @return el cliente guardado, ya con su id.
     */
    @Override
    public Cliente guardar(Cliente cliente) {
        sessionFactory.getCurrentSession().persist(cliente);
        return cliente;
    }
}
