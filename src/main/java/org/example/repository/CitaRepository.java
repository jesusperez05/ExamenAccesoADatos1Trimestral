package org.example.repository;

import lombok.RequiredArgsConstructor;
import org.example.models.Cita;
import org.hibernate.SessionFactory;

import java.util.Optional;

/**
 * Repositorio de citas con Hibernate. Usa la sesión actual del hilo y no gestiona transacciones.
 */
@RequiredArgsConstructor
public class CitaRepository implements Repository<Cita, Integer> {

    private final SessionFactory sessionFactory;

    /**
     * Guarda una cita nueva.
     *
     * @param cita cita que se guarda.
     * @return la cita guardada, ya con su id.
     */
    @Override
    public Cita guardar(Cita cita) {
        sessionFactory.getCurrentSession().persist(cita);
        return cita;
    }

    /**
     * Busca una cita por su id.
     *
     * @param id id de la cita.
     * @return la cita, o vacío si no existe.
     */
    @Override
    public Optional<Cita> buscarPorId(Integer id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Cita.class, id));
    }
}
