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
 * Esta clase es el modelo de datos de la gramatica.
 * obliga a cumplir las reglas haciendo validaciones en cada
 * gramatica insertada. (lanza IllegalArgumentException)
 * no imprime nada por si solo; pues de eso se encarga la vista.
 */
public class Gramatica {

    // el LinkedHashSet es un conjunto que mantiene el orden
    // de inserción; asi se muestra tal como lo escribió
    // el usuario. (no es necesario, pero es mas "leible")
    private final Set<Character> vocabulario = new LinkedHashSet<>();
    private final Set<Character> terminales = new LinkedHashSet<>();
    
    // Character (objeto) y no char para poder guardar null
    // "el simbolo inicial todavia no se ha definido"
    private Character simboloInicial = null;

    // Es una lista porque las producciones se numeran para poder
    // modificarlas o eliminarlas por posición. (no por contenido).
    private final List<Produccion> producciones = new ArrayList<>();


    /** Define V. Reinicia T, S y P porque dependen de V. */
    public void definirVocabulario(Set<Character> simbolos) {
        if (simbolos.isEmpty()) {
            throw new IllegalArgumentException("El vocabulario no puede estar vacío.");
        }
        vocabulario.clear();
        vocabulario.addAll(simbolos);

        // T, S y P se construyen sobre vocabulario; si V
        // cambia podrian quedar simbolos que ya no existen.
        // asi que se vacian para no dejar datos inconsistentes.
        terminales.clear();
        simboloInicial = null;
        producciones.clear();
    }

    /** Define T. Debe ser subconjunto de V y dejar al menos un no terminal. */
    public void definirTerminales(Set<Character> simbolos) {
        if (simbolos.isEmpty()) {
            throw new IllegalArgumentException("El conjunto terminal no puede estar vacío.");
        }

        // se valida T sea subconjunto de V antes de guardar algo.
        for (char c : simbolos) {
            if (!vocabulario.contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' no pertenece al vocabulario.");
            }
        }

        // No terminales = V - T
        // Si T == V no queda ninguno y no habria donde 
        // poner el simbolo incial (que debe ser no terminal)
        // y tampoco habria producciones validas.
        if (simbolos.size() == vocabulario.size()) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un símbolo no terminal (V - T).");
        }
        terminales.clear();
        terminales.addAll(simbolos);
        // al que cambiar que es terminal,
        //  S y P podrian dejar de ser validas.
        // entonces se reinician para que el usuario 
        // las vuelva a definir.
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

    // Modificaciones 

    public void agregarSimbolo(char simbolo, boolean esTerminal) {
        if (vocabulario.contains(simbolo)) {
            throw new IllegalArgumentException("El símbolo '" + simbolo + "' ya existe.");
        }
        vocabulario.add(simbolo);

        // todo terminal tambien es parte de V.
        // por eso siempre se agrega a V primero.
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
        terminales.remove(simbolo); // no pasa nada si no era 
        // terminal
        if (simboloInicial != null && simboloInicial == simbolo) {
            simboloInicial = null;
        }

        // se guarda el tamaño antes y despues para informar
        // cuantas reglas se eliminaron.
        int antes = producciones.size();

        // removeIf borra todas las producciones que cumplan 
        // condición. Se eliminan las reglas que usaban
        // el simbolo para no dejar reglas con simbolos
        // que ya no pertencen a V.
        producciones.removeIf(p -> p.contiene(simbolo));
        return antes - producciones.size();
    }

    public void agregarProduccion(String izquierda, String derecha) {
        Produccion nueva = crearProduccionValida(izquierda, derecha);
        // contains usa Produccion.equals
        // detecta duplicadas por contenido, no por referencia.
        if (producciones.contains(nueva)) {
            throw new IllegalArgumentException("La producción " + nueva + " ya existe.");
        }
        producciones.add(nueva);
    }

    public void reemplazarProduccion(int indice, String izquierda, String derecha) {
        verificarIndice(indice);
        Produccion nueva = crearProduccionValida(izquierda, derecha);
        // Si la nueva existe en otra posicion; seria un duplicado
        // si existe en la misma posicion 
        // se permite porque es reemplazarla por si misma.
        int existente = producciones.indexOf(nueva);
        if (existente >= 0 && existente != indice) {
            throw new IllegalArgumentException("La producción " + nueva + " ya existe.");
        }
        producciones.set(indice, nueva);
    }

    public Produccion eliminarProduccion(int indice) {
        verificarIndice(indice);
        // remove(Int) devuelve el elemento borrado
        // util para mostrar que se elimino
        return producciones.remove(indice);
    }

    // Validaciones internas 

    // estas funciones centreliza todas las reglas de una 
    // produccion valida se usa tanto al agregar
    // como al reemplazor asi no se duplica la validacion
    private Produccion crearProduccionValida(String izquierda, String derecha) {
        if (izquierda.isEmpty()) {
            throw new IllegalArgumentException("El lado izquierdo no puede estar vacío.");
        }

        // gramatica general (tipo 0): el lado izquierdo puede
        // tener varios simbolos
        // ej: CB -> BC pero debe contener al menos un no terminal.

        boolean tieneNoTerminal = false;
        for (char c : izquierda.toCharArray()) {
            if (!vocabulario.contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' (lado izquierdo) no pertenece al vocabulario.");
            }
            if (!terminales.contains(c)) { // está en V no es
                // terminal == > es no terminal
                tieneNoTerminal = true;
            }
        }
        if (!tieneNoTerminal) {
            throw new IllegalArgumentException(
                    "El lado izquierdo debe contener al menos un símbolo no terminal.");
        }

        // el lado derecho puede ser vacio (lambda)
        // el for simplemente no itera
        for (char c : derecha.toCharArray()) {
            if (!vocabulario.contains(c)) {
                throw new IllegalArgumentException(
                        "El símbolo '" + c + "' (lado derecho) no pertenece al vocabulario.");
            }
        }
        return new Produccion(izquierda, derecha);
    }

    // el usuario ve las producciones numerados desde 1, pero 
    // la lista usa indices desde 0
    // el menu resta 1 antes de llamar aqui
    // el mensaje suma 1 para mostrar el numero del usuario
    private void verificarIndice(int indice) {
        if (indice < 0 || indice >= producciones.size()) {
            throw new IllegalArgumentException(
                    "No existe la producción número " + (indice + 1) + ".");
        }
    }

    // Consultas 

    // se devuelven vistas de solo lectura (unmodifiable) 
    // quien las reciba puede 
    // consultar para no alterar V, T o P
    // saltandose las validaciones de esta clase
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

    /** true si ya se definieron los cuatro elementos 
     * de la gramática. */
    // Los servicios pertencia y generacion exigen esto antes 
    // ejecutarse
    public boolean estaCompleta() {
        return !vocabulario.isEmpty()
                && !terminales.isEmpty()
                && simboloInicial != null
                && !producciones.isEmpty();
    }

    // Presentación 

    // convierte {a, b} a texto (cadena) "{a, b}"
    // StringJoiner (separador, prefijo, sufijo)
    // evita la coma sobrante al final que daria un
    // ciclo con concatenacion manual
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
            // i + 1 numeracion visible desde 1 (ver verificarIndice)
            sb.append("  ").append(i + 1).append(") ").append(producciones.get(i)).append("\n");
        }
        sb.append("}");
        return sb.toString();
    }
}
