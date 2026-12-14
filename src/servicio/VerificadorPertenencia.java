package servicio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Gramatica;
import modelo.Produccion;

/** Decide si una frase pertenece al lenguaje generado por la gramática. 
 * metodo: busqueda en anchura (bfs) sobre las formas
 * setenciales, partiendo de S 
 * y aplicando producciones hasta encontrar la frase o agotar las
 * posibilidades.
*/
public class VerificadorPertenencia {

    // tres posibles respuestas ( y no solo si/no) porque en 
    // gramaticas con reglas que acortan la cadena
    // no siempre se puede demostrar que una frase no pertence

    public enum Veredicto { PERTENECE, NO_PERTENECE, INDETERMINADO }

    /** derivacion: formas desde S hasta la frase (solo si pertenece). 
     * record es una clase inmutable compacta;
     * vsc genera constructor y getters
     * de sus funciones automaticamente
    */
    public record Resultado(Veredicto veredicto, List<String> derivacion, String detalle) {
    }

    // tope de formas distintas a explorar: protege la memoria
    // si la busqueda explota
    public static final int MAX_ESTADOS = 2_000_000;
    /** Margen de longitud extra cuando hay producciones que acortan la cadena.
     * si hay reglas que se acortan, una derivacion puede necesitar
     * pasar por formas mas largas que la frase 
     * antes de reducirse; este margen permite explorarlas
     */
    public static final int MARGEN_CONTRACTIVA = 10;

    public Resultado verificar(Gramatica g, String frase) {
        if (!g.estaCompleta()) {
            throw new IllegalStateException("La gramática está incompleta.");
        }

        // se rechazan de entrada frases con simbolos que no son 
        // terminales: no pueden pertenecer al lenguaje
        // y es mejor evitar el error que responder no pertenece
        for (char c : frase.toCharArray()) {
            if (!g.getTerminales().contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' de la frase no es un terminal de la gramática.");
            }
        }

        List<Produccion> producciones = g.getProducciones();
        boolean contractiva = Derivador.esContractiva(producciones);
        // limite de poda sin reglas contractivas una forma mas larga
        // que la frase jamas podra convertirse en ella, asi que 
        // se descarta 
        int limite = contractiva ? frase.length() + MARGEN_CONTRACTIVA : frase.length();

        // forma inicial: S como cadena de un caracter
        String origen = String.valueOf(g.getSimboloInicial());
        // padre cumple dos funciones:
        // conjunto de formas ya visitadas (containsKey)
        // recuerda de que forma proviene cada una
        // para poder reconstruir la derivacion al final
        // la forma inicial de padre es null
        Map<String, String> padre = new HashMap<>();
        // cola FIFO (first in first out): bfs explora primero
        // todas las formas de 1 paso, luego 2, y asi
        // por eso la derivacion encontrada es la mas corta 
        Deque<String> cola = new ArrayDeque<>();
        padre.put(origen, null);
        cola.add(origen);
        // marca si alguna forma fue descartada por longitud
        // se usa al final para saber si la respuesta "no"
        // es definitiva
        boolean podado = false;

        while (!cola.isEmpty()) {
            String actual = cola.poll(); // saca la forma mas antiagua de la cola
            if (actual.equals(frase)) {
                return new Resultado(Veredicto.PERTENECE, reconstruir(padre, actual), "");
            }
            for (String sig : Derivador.aplicarUnPaso(actual, producciones)) {
                if (sig.length() > limite) {
                    podado = true;
                    continue; // demasiado larga, no se explora
                }
                if (padre.containsKey(sig)) {
                    continue; // ya visitada, evita ciclos y
                    // trabajo repetido
                }
                if (padre.size() >= MAX_ESTADOS) {
                    return new Resultado(Veredicto.INDETERMINADO, List.of(),
                            "Se alcanzó el límite de exploración (" + MAX_ESTADOS
                                    + " formas) sin encontrar la frase.");
                }
                padre.put(sig, actual); // se registra de donde viene
                cola.add(sig);
            }
        }

        // la cola se vació. se ecploro todo lo permitido
        // y no aparecio la frase
        // si no hay regñlas contractivas, la poda fue segura
        // si no se podo nada, se exploraron todas las formas alcanzables
        if (!contractiva || !podado) {
            return new Resultado(Veredicto.NO_PERTENECE, List.of(), "");
        }

        // hay reglas contractivas y se descartaron formas largas
        // podria existir una derivacion que pase por formas más
        // largas que el limite y no se puede afirmar
        return new Resultado(Veredicto.INDETERMINADO, List.of(),
                "La gramática tiene producciones que acortan la cadena; no se encontró la "
                        + "frase dentro del límite de longitud explorado (" + limite + ").");
    }

    // recorre el mapa padre desde la frase hacia atras 
    // hasta llegar a S (cuyo padre es null)
    // y luego invierte la lista para mostrarla de S hacia la frase
    private List<String> reconstruir(Map<String, String> padre, String fin) {
        List<String> camino = new ArrayList<>();
        for (String f = fin; f != null; f = padre.get(f)) {
            camino.add(f);
        }
        Collections.reverse(camino);
        return camino;
    }
}
