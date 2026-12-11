package org.example.repository;

import lombok.RequiredArgsConstructor;
import org.example.models.Cliente;
import org.hibernate.SessionFactory;

import java.util.Optional;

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

    /**
     * Busca un cliente por su id.
     *
     * @param id id del cliente.
     * @return el cliente, o vacío si no existe.
     */
    @Override
    public Optional<Cliente> buscarPorId(Integer id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Cliente.class, id));
    }

    /**
     * Busca un cliente por su id cargando también todas sus citas.
     *
     * @param id id del cliente.
     * @return el cliente con sus citas, o vacío si no existe.
     */
    public Optional<Cliente> buscarConCitas(Integer id) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery("SELECT c FROM Cliente c LEFT JOIN FETCH c.citas WHERE c.id = :id", Cliente.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }
}
