package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Optional;

/**
 * Proveedor único de la {@link SessionFactory} de Hibernate (Singleton).
 *
 * <p>Se construye una sola vez a partir de {@code hibernate.cfg.xml}. El usuario y la
 * contraseña se leen de las variables de entorno {@code DB_USER} y {@code DB_PASSWORD};
 * si alguna no existe se lanza una excepción.</p>
 */
public class SessionFactoryProvider {

    private static final SessionFactory SESSION_FACTORY = crearSessionFactory();

    private SessionFactoryProvider() {
    }

    /**
     * Devuelve la instancia compartida de la {@link SessionFactory}.
     *
     * @return la SessionFactory configurada.
     */
    public static SessionFactory obtenerSessionFactory() {
        return SESSION_FACTORY;
    }

    /**
     * Cierra la {@link SessionFactory} al terminar la aplicación.
     */
    public static void cerrar() {
        SESSION_FACTORY.close();
    }

    private static SessionFactory crearSessionFactory() {
        return new Configuration()
                .configure()
                .setProperty("hibernate.connection.username", leerVariable("DB_USER"))
                .setProperty("hibernate.connection.password", leerVariable("DB_PASSWORD"))
                .buildSessionFactory();
    }

    private static String leerVariable(String nombre) {
        return Optional.ofNullable(System.getenv(nombre))
                .orElseThrow(() -> new IllegalStateException("Falta la variable de entorno " + nombre));
    }
}
