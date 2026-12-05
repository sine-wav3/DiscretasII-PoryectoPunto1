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

/** Decide si una frase pertenece al lenguaje generado por la gramática. */
public class VerificadorPertenencia {

    public enum Veredicto { PERTENECE, NO_PERTENECE, INDETERMINADO }

    /** derivacion: formas desde S hasta la frase (solo si PERTENECE). */
    public record Resultado(Veredicto veredicto, List<String> derivacion, String detalle) {
    }

    public static final int MAX_ESTADOS = 2_000_000;
    /** Margen de longitud extra cuando hay producciones que acortan la cadena. */
    public static final int MARGEN_CONTRACTIVA = 10;

    public Resultado verificar(Gramatica g, String frase) {
        if (!g.estaCompleta()) {
            throw new IllegalStateException("La gramática está incompleta.");
        }
        for (char c : frase.toCharArray()) {
            if (!g.getTerminales().contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' de la frase no es un terminal de la gramática.");
            }
        }

        List<Produccion> producciones = g.getProducciones();
        boolean contractiva = Derivador.esContractiva(producciones);
        int limite = contractiva ? frase.length() + MARGEN_CONTRACTIVA : frase.length();

        String origen = String.valueOf(g.getSimboloInicial());
        Map<String, String> padre = new HashMap<>();
        Deque<String> cola = new ArrayDeque<>();
        padre.put(origen, null);
        cola.add(origen);
        boolean podado = false;

        while (!cola.isEmpty()) {
            String actual = cola.poll();
            if (actual.equals(frase)) {
                return new Resultado(Veredicto.PERTENECE, reconstruir(padre, actual), "");
            }
            for (String sig : Derivador.aplicarUnPaso(actual, producciones)) {
                if (sig.length() > limite) {
                    podado = true;
                    continue;
                }
                if (padre.containsKey(sig)) {
                    continue;
                }
                if (padre.size() >= MAX_ESTADOS) {
                    return new Resultado(Veredicto.INDETERMINADO, List.of(),
                            "Se alcanzó el límite de exploración (" + MAX_ESTADOS
                                    + " formas) sin encontrar la frase.");
                }
                padre.put(sig, actual);
                cola.add(sig);
            }
        }

        // Si ninguna producción acorta la cadena, podar por longitud es seguro.
        if (!contractiva || !podado) {
            return new Resultado(Veredicto.NO_PERTENECE, List.of(), "");
        }
        return new Resultado(Veredicto.INDETERMINADO, List.of(),
                "La gramática tiene producciones que acortan la cadena; no se encontró la "
                        + "frase dentro del límite de longitud explorado (" + limite + ").");
    }

    private List<String> reconstruir(Map<String, String> padre, String fin) {
        List<String> camino = new ArrayList<>();
        for (String f = fin; f != null; f = padre.get(f)) {
            camino.add(f);
        }
        Collections.reverse(camino);
        return camino;
    }
}
