package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Gramática G = (V, T, S, P).
 * V: vocabulario, T: terminales (subconjunto de V),
 * S: símbolo inicial (no terminal), P: producciones.
 * Los símbolos son de un solo carácter.
 */
public class Gramatica {

    private final Set<Character> vocabulario = new LinkedHashSet<>();
    private final Set<Character> terminales = new LinkedHashSet<>();
    private Character simboloInicial = null;
    private final List<Produccion> producciones = new ArrayList<>();

    // ---------------------- Ingreso inicial ----------------------

    /** Define V. Reinicia T, S y P porque dependen de V. */
    public void definirVocabulario(Set<Character> simbolos) {
        if (simbolos.isEmpty()) {
            throw new IllegalArgumentException("El vocabulario no puede estar vacío.");
        }
        vocabulario.clear();
        vocabulario.addAll(simbolos);
        terminales.clear();
        simboloInicial = null;
        producciones.clear();
    }

    /** Define T. Debe ser subconjunto de V y dejar al menos un no terminal. */
    public void definirTerminales(Set<Character> simbolos) {
        if (simbolos.isEmpty()) {
            throw new IllegalArgumentException("El conjunto terminal no puede estar vacío.");
        }
        for (char c : simbolos) {
            if (!vocabulario.contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' no pertenece al vocabulario.");
            }
        }
        if (simbolos.size() == vocabulario.size()) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un símbolo no terminal (V - T).");
        }
        terminales.clear();
        terminales.addAll(simbolos);
        simboloInicial = null;
        producciones.clear();
    }

    /** Define S. Debe pertenecer a V y no ser terminal. */
    public void definirSimboloInicial(char simbolo) {
        if (!vocabulario.contains(simbolo)) {
            throw new IllegalArgumentException(
                    "El símbolo '" + simbolo + "' no pertenece al vocabulario.");
        }
        if (terminales.contains(simbolo)) {
            throw new IllegalArgumentException("El símbolo inicial debe ser un no terminal.");
        }
        simboloInicial = simbolo;
    }

    // ---------------------- Modificaciones ----------------------

    public void agregarSimbolo(char simbolo, boolean esTerminal) {
        if (vocabulario.contains(simbolo)) {
            throw new IllegalArgumentException("El símbolo '" + simbolo + "' ya existe.");
        }
        vocabulario.add(simbolo);
        if (esTerminal) {
            terminales.add(simbolo);
        }
    }

    /**
     * Elimina un símbolo de V (y de T si estaba), borra el símbolo inicial si
     * era ese, y elimina las producciones que lo usan.
     * @return cantidad de producciones eliminadas
     */
    public int eliminarSimbolo(char simbolo) {
        if (!vocabulario.contains(simbolo)) {
            throw new IllegalArgumentException("El símbolo '" + simbolo + "' no existe.");
        }
        vocabulario.remove(simbolo);
        terminales.remove(simbolo);
        if (simboloInicial != null && simboloInicial == simbolo) {
            simboloInicial = null;
        }
        int antes = producciones.size();
        producciones.removeIf(p -> p.contiene(simbolo));
        return antes - producciones.size();
    }

    public void agregarProduccion(String izquierda, String derecha) {
        Produccion nueva = crearProduccionValida(izquierda, derecha);
        if (producciones.contains(nueva)) {
            throw new IllegalArgumentException("La producción " + nueva + " ya existe.");
        }
        producciones.add(nueva);
    }

    public void reemplazarProduccion(int indice, String izquierda, String derecha) {
        verificarIndice(indice);
        Produccion nueva = crearProduccionValida(izquierda, derecha);
        int existente = producciones.indexOf(nueva);
        if (existente >= 0 && existente != indice) {
            throw new IllegalArgumentException("La producción " + nueva + " ya existe.");
        }
        producciones.set(indice, nueva);
    }

    public Produccion eliminarProduccion(int indice) {
        verificarIndice(indice);
        return producciones.remove(indice);
    }

    // ---------------------- Validaciones internas ----------------------

    private Produccion crearProduccionValida(String izquierda, String derecha) {
        if (izquierda.isEmpty()) {
            throw new IllegalArgumentException("El lado izquierdo no puede estar vacío.");
        }
        boolean tieneNoTerminal = false;
        for (char c : izquierda.toCharArray()) {
            if (!vocabulario.contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' (lado izquierdo) no pertenece al vocabulario.");
            }
            if (!terminales.contains(c)) {
                tieneNoTerminal = true;
            }
        }
        if (!tieneNoTerminal) {
            throw new IllegalArgumentException(
                    "El lado izquierdo debe contener al menos un símbolo no terminal.");
        }
        for (char c : derecha.toCharArray()) {
            if (!vocabulario.contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' (lado derecho) no pertenece al vocabulario.");
            }
        }
        return new Produccion(izquierda, derecha);
    }

    private void verificarIndice(int indice) {
        if (indice < 0 || indice >= producciones.size()) {
            throw new IllegalArgumentException(
                    "No existe la producción número " + (indice + 1) + ".");
        }
    }

    // ---------------------- Consultas ----------------------

    public Set<Character> getVocabulario() {
        return Collections.unmodifiableSet(vocabulario);
    }

    public Set<Character> getTerminales() {
        return Collections.unmodifiableSet(terminales);
    }

    /** V - T */
    public Set<Character> getNoTerminales() {
        Set<Character> noTerminales = new LinkedHashSet<>(vocabulario);
        noTerminales.removeAll(terminales);
        return noTerminales;
    }

    public Character getSimboloInicial() {
        return simboloInicial;
    }

    public List<Produccion> getProducciones() {
        return Collections.unmodifiableList(producciones);
    }

    /** true si ya se definieron los cuatro elementos de la gramática. */
    public boolean estaCompleta() {
        return !vocabulario.isEmpty()
                && !terminales.isEmpty()
                && simboloInicial != null
                && !producciones.isEmpty();
    }

    // ---------------------- Presentación ----------------------

    private static String conjuntoATexto(Set<Character> conjunto) {
        StringJoiner sj = new StringJoiner(", ", "{", "}");
        for (char c : conjunto) {
            sj.add(String.valueOf(c));
        }
        return sj.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("G = (V, T, S, P)\n");
        sb.append("V = ").append(conjuntoATexto(vocabulario)).append("\n");
        sb.append("T = ").append(conjuntoATexto(terminales)).append("\n");
        sb.append("S = ").append(simboloInicial == null ? "(sin definir)" : simboloInicial)
          .append("\n");
        sb.append("P = {\n");
        if (producciones.isEmpty()) {
            sb.append("  (sin producciones)\n");
        }
        for (int i = 0; i < producciones.size(); i++) {
            sb.append("  ").append(i + 1).append(") ").append(producciones.get(i)).append("\n");
        }
        sb.append("}");
        return sb.toString();
    }
}
