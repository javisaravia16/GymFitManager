package com.gymfit.manager;

/**
 * Clase con el método main que se indica en el JAR ejecutable.
 *
 * No hereda de Application a propósito: si la clase principal de un JAR
 * hereda de Application y JavaFX no está como módulo, Java da el error
 * "faltan componentes del runtime de JavaFX". Con esta clase intermedia
 * el JAR (que lleva las librerías de JavaFX dentro) arranca con java -jar.
 */
public class Launcher {

    public static void main(String[] args) {
        GymFitApplication.main(args);
    }
}
