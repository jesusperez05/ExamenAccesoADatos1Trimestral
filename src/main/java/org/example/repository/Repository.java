package org.example.repository;

import java.util.Optional;

/**
 * Operaciones comunes de acceso a datos para una entidad.
 *
 * <p>Los repositorios trabajan con la sesión actual de Hibernate y no gestionan transacciones.</p>
 *
 * @param <T>  tipo de la entidad.
 * @param <ID> tipo del identificador de la entidad.
 */
public interface Repository<T, ID> {

    /**
     * Guarda una entidad nueva en la base de datos.
     *
     * @param entidad entidad que se guarda.
     * @return la entidad guardada, ya con su identificador.
     */
    T guardar(T entidad);

    /**
     * Busca una entidad por su identificador.
     *
     * @param id identificador de la entidad.
     * @return la entidad encontrada, o vacío si no existe.
     */
    Optional<T> buscarPorId(ID id);
}
