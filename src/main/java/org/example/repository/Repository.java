package org.example.repository;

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
}
