package servicio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import modelo.Gramatica;
import modelo.Produccion;

/** Genera frases (cadenas solo de terminales) derivables desde S. */
public class GeneradorFrases {

    public static final int MAX_ESTADOS = 2_000_000;

    /**
     * frases: las frases encontradas (la cadena vacía aparece como "").
     * llegoAlLimite: true si no se logró completar la cantidad pedida.
     * motivo: explicación del límite (vacío si llegoAlLimite es false).
     */
    public record Resultado(List<String> frases, boolean llegoAlLimite, String motivo) {
    }

    public Resultado generar(Gramatica g, int cantidad, int longitudMax) {
        if (!g.estaCompleta()) {
            throw new IllegalStateException("La gramática está incompleta.");
        }
        List<Produccion> producciones = g.getProducciones();
        Set<Character> terminales = g.getTerminales();
        String origen = String.valueOf(g.getSimboloInicial());

        Set<String> visitadas = new HashSet<>();
        Deque<String> cola = new ArrayDeque<>();
        List<String> frases = new ArrayList<>();
        visitadas.add(origen);
        cola.add(origen);
        boolean podado = false;

        while (!cola.isEmpty()) {
            String actual = cola.poll();

            if (Derivador.esTerminal(actual, terminales)) {
                frases.add(actual);
                if (frases.size() == cantidad) {
                    return new Resultado(frases, false, "");
                }
                continue;
            }

            for (String sig : Derivador.aplicarUnPaso(actual, producciones)) {
                if (sig.length() > longitudMax) {
                    podado = true;
                    continue;
                }
                if (visitadas.contains(sig)) {
                    continue;
                }
                if (visitadas.size() >= MAX_ESTADOS) {
                    return new Resultado(frases, true,
                            "Se alcanzó el límite de exploración (" + MAX_ESTADOS
                                    + " formas). Pruebe con una longitud máxima menor.");
                }
                visitadas.add(sig);
                cola.add(sig);
            }
        }

        if (podado) {
            return new Resultado(frases, true,
                    "Con formas intermedias de hasta " + longitudMax + " símbolos solo se "
                            + "encontraron " + frases.size() + " frases. "
                            + "Aumente la longitud máxima para buscar más.");
        }
        return new Resultado(frases, true,
                "La gramática solo genera " + frases.size()
                        + " frases distintas (el lenguaje es finito).");
    }
}