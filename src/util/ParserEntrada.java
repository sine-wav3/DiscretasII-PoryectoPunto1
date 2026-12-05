package util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import modelo.Produccion;

/** Convierte el texto escrito por el usuario en símbolos y producciones. */
public final class ParserEntrada {

    private ParserEntrada() {
    }

    /** "S, A, a, b" -> {S, A, a, b}. Cada símbolo debe ser un solo carácter. */
    public static Set<Character> parsearSimbolos(String linea) {
        if (linea == null || linea.isBlank()) {
            throw new IllegalArgumentException("No ingresó ningún símbolo.");
        }
        Set<Character> resultado = new LinkedHashSet<>();
        for (String token : linea.trim().split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.length() != 1) {
                throw new IllegalArgumentException("\"" + token
                        + "\" no es válido: cada símbolo debe ser un solo carácter "
                        + "y estar separado por comas.");
            }
            resultado.add(token.charAt(0));
        }
        return resultado;
    }

    /**
     * "S -> aSb | ab | lambda" -> [S->aSb, S->ab, S->lambda].
     * La cadena vacía se escribe: lambda (también se acepta λ o ε).
     */
    public static List<Produccion> parsearProducciones(String linea) {
        int flecha = linea.indexOf("->");
        if (flecha < 0) {
            throw new IllegalArgumentException(
                    "Formato inválido. Use: izquierda -> derecha1 | derecha2");
        }
        String izquierda = quitarEspacios(linea.substring(0, flecha));
        if (izquierda.isEmpty()) {
            throw new IllegalArgumentException("Falta el lado izquierdo de la producción.");
        }

        List<Produccion> lista = new ArrayList<>();
        for (String alternativa : linea.substring(flecha + 2).split("\\|", -1)) {
            String derecha = quitarEspacios(alternativa);
            if (derecha.equalsIgnoreCase(Produccion.LAMBDA)
                    || derecha.equals("λ") || derecha.equals("ε")) {
                derecha = "";
            } else if (derecha.isEmpty()) {
                throw new IllegalArgumentException(
                        "Alternativa vacía. Para la cadena vacía escriba lambda.");
            }
            lista.add(new Produccion(izquierda, derecha));
        }
        return lista;
    }

    private static String quitarEspacios(String texto) {
        return texto.replaceAll("\\s+", "");
    }
}
