package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * A backend egyetlen belépési pontja a frontend számára.
 * A frontend elindítja a Spring contextet, majd kikéri belőle a repository-kat:
 * <pre>
 * Backend.start();
 * List&lt;Movie&gt; filmek = Backend.get(MovieRepository.class).findAll();
 * </pre>
 */
public final class Backend {

    private static ConfigurableApplicationContext context;

    private Backend() {
    }

    /**
     * Elindítja a backendet (adatbázis, kezdőadatok, repository-k). Ha már fut, nem csinál semmit.
     */
    public static synchronized void start() {
        if (context == null) {
            context = SpringApplication.run(BackendApplication.class);
        }
    }

    /**
     * Leállítja a backendet és lezárja az adatbázist. Ha nem fut, nem csinál semmit.
     */
    public static synchronized void stop() {
        if (context != null) {
            context.close();
            context = null;
        }
    }

    /**
     * Kikéri a futó backendből a megadott típusú objektumot, például egy repository-t.
     *
     * @param type a kért típus, például MovieRepository.class
     * @param <T>  a kért típus
     * @return a backend objektuma
     * @throws IllegalStateException ha a backend még nem indult el
     */
    public static synchronized <T> T get(Class<T> type) {
        if (context == null) {
            throw new IllegalStateException("A backend nem fut, előbb hívd meg: Backend.start()");
        }
        return context.getBean(type);
    }
}
