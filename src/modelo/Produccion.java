package modelo;

import java.util.Objects;

/**
 * Una regla de producción: izquierda -> derecha.
 * Si la parte derecha es "" representa la cadena vacía (lambda).
 */
public class Produccion {

    public static final String LAMBDA = "lambda";

    private final String izquierda;
    private final String derecha;

    public Produccion(String izquierda, String derecha) {
        this.izquierda = izquierda;
        this.derecha = derecha;
    }

    public String getIzquierda() {
        return izquierda;
    }

    public String getDerecha() {
        return derecha;
    }

    public boolean esLambda() {
        return derecha.isEmpty();
    }

    /** Indica si el símbolo aparece en alguno de los dos lados. */
    public boolean contiene(char simbolo) {
        return izquierda.indexOf(simbolo) >= 0 || derecha.indexOf(simbolo) >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produccion)) return false;
        Produccion otra = (Produccion) o;
        return izquierda.equals(otra.izquierda) && derecha.equals(otra.derecha);
    }

    @Override
    public int hashCode() {
        return Objects.hash(izquierda, derecha);
    }

    @Override
    public String toString() {
        return izquierda + " -> " + (esLambda() ? LAMBDA : derecha);
    }
}