package modelo;

import java.util.Objects;

/** 
 Una regla de producción: izquierda -> derecha.
 Si la parte derecha es "" representa la cadena vacía (lambda).
 Esta clase es inmutable; una vez creada no cambia. La decisión 
 fue tomada porque asi se puede guardar en lustas y compararla
 sin que alguien la modifique por accidente.
 "modificar" una regla se reemplaza por otra nueva.
 */
public class Produccion {

    // esta es la palabra que el usuario escribe para la cadena
    // vacia. Es una constante publica para que el parser, el menu
    // y la función toString() usen exactamente la misma palabra.
    public static final String LAMBDA = "lambda";

    // Cada lado es un string porque cada simbolo es un caracter.
    // "aSb" = 'a', 'S', 'b'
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

    // internamente lamba es la cadena vacia real. 
    // esto se usa para evitar repetir "derecha.isEmpty()" por
    // todo el codigo y deja clara la intención de la función.
    public boolean esLambda() {
        return derecha.isEmpty();
    }

    /** Indica si el símbolo aparece en alguno de los dos lados. */
    public boolean contiene(char simbolo) {
        // la función indexOf devuelve -1 si el caracter no está.
        // >= 0 significar que si aparece.
        // esto lo usa Gramatica.eliminarSimbolo para borrar
        // las reglas que usan ese simbolo.
        return izquierda.indexOf(simbolo) >= 0 || derecha.indexOf(simbolo) >= 0;
    }

    //equals y hashCode son necesarios para la comparación
    // de dos producciones POR CONTENIDO. (no por referencia)
    //Sin esto, producciones.contains(nueva) nunca detectaria
    // un duplicado.
    // Para java, dos obejtos distintos con el
    // mismo texto no serian iguales. Por eso se 
    // sobreescriben equals y hashCode.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produccion)) return false;
        Produccion otra = (Produccion) o;
        return izquierda.equals(otra.izquierda) && derecha.equals(otra.derecha);
    }

    // si dos objetos son equals (la función devuelve true)
    // deben de tener el mismo hashcode. 
    @Override
    public int hashCode() {
        return Objects.hash(izquierda, derecha);// Objects,.hash
        // combina los dos campos usados en equals 
        // para generar un hashcode.
    }

    // lambda se muestra como la palabra lambda
    // en vez de dejar el lado derecho vacio
    // porque se veria raro "S ->  " en la lista de reglas.
    @Override
    public String toString() {
        return izquierda + " -> " + (esLambda() ? LAMBDA : derecha);
    }
}