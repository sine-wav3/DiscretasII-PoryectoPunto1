package servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import modelo.Produccion;

/** Utilidades para derivar formas sentenciales (secuencias de símbolos). */
public final class Derivador {

    private Derivador() {
    }

    /**
     * Todas las formas que resultan de aplicar UNA producción, en UNA posición,
     * a la forma dada. Puede devolver repetidos.
     */
    public static List<String> aplicarUnPaso(String forma, List<Produccion> producciones) {
        List<String> resultado = new ArrayList<>();
        for (Produccion p : producciones) {
            String izq = p.getIzquierda();
            String der = p.getDerecha();
            int pos = forma.indexOf(izq);
            while (pos >= 0) {
                resultado.add(forma.substring(0, pos) + der + forma.substring(pos + izq.length()));
                pos = forma.indexOf(izq, pos + 1);
            }
        }
        return resultado;
    }

    /** true si alguna producción reduce la longitud (|derecha| < |izquierda|). */
    public static boolean esContractiva(List<Produccion> producciones) {
        for (Produccion p : producciones) {
            if (p.getDerecha().length() < p.getIzquierda().length()) {
                return true;
            }
        }
        return false;
    }

    /** true si todos los símbolos de la forma son terminales (la cadena vacía cuenta). */
    public static boolean esTerminal(String forma, Set<Character> terminales) {
        for (char c : forma.toCharArray()) {
            if (!terminales.contains(c)) {
                return false;
            }
        }
        return true;
    }
}