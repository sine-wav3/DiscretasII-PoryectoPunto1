package servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import modelo.Produccion;

/** Utilidades para derivar formas sentenciales 
 * (secuencias de símbolos). 
 * Una forma sentencial es cualquier cadena de simbolos
 * (terminales y no terminales) que se puede obetener a partir 
 * de S aplicando producciones 
 * esta clase la comparte el verificador y el generador*/
public final class Derivador {

    private Derivador() {
    }

    /**
     * Todas las formas que resultan de aplicar una producción, en UNA posición,
     * a la forma dada. Puede devolver repetidos.
     */
    public static List<String> aplicarUnPaso(String forma, List<Produccion> producciones) {
        List<String> resultado = new ArrayList<>();
        for (Produccion p : producciones) {
            String izq = p.getIzquierda();
            String der = p.getDerecha();
            // se busca la primera aparicion del lado izquierdo
            //de la forma:
            int pos = forma.indexOf(izq);
            // y se repite para todas las apariciones del lado
            //izquierdo. una regla puede aplicarse entonces
            // en varias posiciones y cada una produce una
            // forma distinta
            // que es importante patra no perder derivaciones validas
            while (pos >= 0) {
                // reemplazo es lo que esta antes 
                // + el lado derecho
                // + lo que está despues del lado izquierdo encontrado
                resultado.add(forma.substring(0, pos) + der + forma.substring(pos + izq.length()));
                // pos + 1 para detectar apariciones que se solapan
                pos = forma.indexOf(izq, pos + 1);
            }
        }
        return resultado;
    }

    /** true si alguna producción reduce la longitud (|derecha| < |izquierda|). */
    public static boolean esContractiva(List<Produccion> producciones) {
        // si ninguna regla acorta la cadena, las formas solo 
        // pueden crecer o mantenerse. entonces una forma mas 
        // larga que la frase buscada nunca podra ser igual a ella
        // y se puede descartar. esto es lo que hace que el 
        // verificador sea decidible en ese caso. las reglas
        // lambda cuentan:
        // su derecha tiene longitud 0, menor que la izquierda
        for (Produccion p : producciones) {
            if (p.getDerecha().length() < p.getIzquierda().length()) {
                return true;
            }
        }
        return false;
    }

    /** true si todos los símbolos de la forma son terminales (la cadena vacía cuenta). */
    public static boolean esTerminal(String forma, Set<Character> terminales) {
        // una forma sin no terminales es una frase del lenguaje
        // para la cadena vacia el for no itera
        // y devuelve true (lambda siendo una frase valida)
        for (char c : forma.toCharArray()) {
            if (!terminales.contains(c)) {
                return false;
            }
        }
        return true;
    }
}