package util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import modelo.Produccion;

/** Convierte el texto escrito por el usuario en 
 * símbolos y producciones. 
 * solo traduce texto a objetos; no valida contra la gramatica
 * eso lo hace Gramatica.agregarProduccion() 
 * y Gramatica.agregarSimbolos()
 * asi cada clase tiene una unica responsabilidad 
 * 
 * */
public final class ParserEntrada {

    private ParserEntrada() {
    }

    /** "S, A, a, b" -> {S, A, a, b}. 
     * Cada símbolo debe ser un solo carácter. */
    public static Set<Character> parsearSimbolos(String linea) {
        if (linea == null || linea.isBlank()) {
            throw new IllegalArgumentException("No ingresó ningún símbolo.");
        }
        Set<Character> resultado = new LinkedHashSet<>();
        // la expresion regular "[,\\s]+
        //  significa "una o más comas o espacios"
        // porque asi acepta "S, A, a" o "S,A,a" o "S A a"
        // por igual. trim() quita los espacios de los extremos
        // para no generar un token vacio al inicio 
        for (String token : linea.trim().split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue; // por seguridad, aunque con trim() 
                // no deberia pasar. Esto evita que un token vacio
                // genere un error de indexOf() 
                // en la siguiente linea
            }
            // un token de 2+ caracteres ("ab")
            // indica que el usuario olvidó
            // la coma
            if (token.length() != 1) {
                throw new IllegalArgumentException("\"" + token
                        + "\" no es válido: cada símbolo debe ser un solo carácter "
                        + "y estar separado por comas.");
            }

            //al a ser un set, escribir dos veces el mismo
            // simbolo no lo duplica
            resultado.add(token.charAt(0));
        }
        return resultado;
    }

    /**
     * "S -> aSb | ab | lambda" -> [S->aSb, S->ab, S->lambda].
     * La cadena vacía se escribe: lambda (también se acepta λ o ε).
     */
    public static List<Produccion> parsearProducciones(String linea) {
        // indexOf("->") busca la flecha que separa los dos lados
        int flecha = linea.indexOf("->");
        if (flecha < 0) {
            throw new IllegalArgumentException(
                    "Formato inválido. Use: izquierda -> derecha1 | derecha2");
        }
        // substring(0, flecha) = todo lo que está
        // antes de la flecha
        String izquierda = quitarEspacios(linea.substring(0, flecha));
        if (izquierda.isEmpty()) {
            throw new IllegalArgumentException("Falta el lado izquierdo de la producción.");
        }

        List<Produccion> lista = new ArrayList<>();
        // flecha + 2 se salta los dos caracteres 
        // de la flecha y el espacio
        // split("\\|", -1) la barra | es un caracter especial en regex
        // por eso se escapa 
        // el -1 hace que split conserve las alternativas vacias al final
        // ejemplo: "a|" daria ["a", ""]
        //sin el descartarian en silencio y no detectariamos
        // el error
        for (String alternativa : linea.substring(flecha + 2).split("\\|", -1)) {
            String derecha = quitarEspacios(alternativa);
            // equalsIgnoreCase() permite 
            // "lambda", "Lambda", "LAMBDA" o "lAmBdA"
            if (derecha.equalsIgnoreCase(Produccion.LAMBDA)
                    || derecha.equals("λ") || derecha.equals("ε")) {
                derecha = ""; // representacion interna de la cadena vacia
            } else if (derecha.isEmpty()) {
                // alternativa vacia a manera de error
                // evita crear una regla lambda sin querer
                // S -< a|
                // lambda debe escribirse explicitamente
                throw new IllegalArgumentException(
                        "Alternativa vacía. Para la cadena vacía escriba lambda.");
            }
            lista.add(new Produccion(izquierda, derecha));
        }
        return lista;
    }

    // elimina todos los espacios 
    // porque los espacios no son simbolos
    //"\\s+" = uno o más espacios, tabs o saltos de linea
    private static String quitarEspacios(String texto) {
        return texto.replaceAll("\\s+", "");
    }
}
