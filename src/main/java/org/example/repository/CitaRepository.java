package org.example.repository;

import lombok.RequiredArgsConstructor;
import org.example.models.Cita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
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

    /**
     * Busca las citas cuyo importe supera el indicado, cargando también su cliente,
     * ordenadas de mayor a menor importe.
     *
     * @param importe importe que deben superar las citas.
     * @return citas encontradas; vacía si no hay ninguna.
     */
    public List<Cita> buscarConImporteMayorQue(BigDecimal importe) {
        return sessionFactory.getCurrentSession()
                .createSelectionQuery("SELECT ci FROM Cita ci JOIN FETCH ci.cliente WHERE ci.importe > :importe ORDER BY ci.importe DESC", Cita.class)
                .setParameter("importe", importe)
                .getResultList();
    }
}
