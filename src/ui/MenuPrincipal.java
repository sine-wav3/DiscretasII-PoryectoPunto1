package ui;

import java.util.ArrayList;
import java.util.List;
import modelo.Gramatica;
import modelo.Produccion;
import servicio.GeneradorFrases;
import servicio.VerificadorPertenencia;
import util.ParserEntrada;

public class MenuPrincipal {

    private final Consola consola = new Consola();
    private final Gramatica gramatica = new Gramatica();
    private final VerificadorPertenencia verificador = new VerificadorPertenencia();
    private final GeneradorFrases generador = new GeneradorFrases();

    public void iniciar() {
        boolean salir = false;
        while (!salir) {
            System.out.println("\n===== GRAMATICAS FORMALES =====");
            System.out.println("1. Ingresar gramática completa");
            System.out.println("2. Modificar gramática");
            System.out.println("3. Mostrar gramática");
            System.out.println("4. Verificar si una frase pertenece a la gramática");
            System.out.println("5. Generar frases de la gramática");
            System.out.println("0. Salir");
            int opcion = consola.leerEntero("Opción: ");
            switch (opcion) {
                case 1 -> ingresarGramatica();
                case 2 -> menuModificar();
                case 3 -> mostrarGramatica();
                case 4 -> verificarFrase();
                case 5 -> generarFrases();
                case 0 -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }
        System.out.println("¡Hasta pronto!");
    }

    // ---------------------- Opción 1: ingreso ----------------------

    private void ingresarGramatica() {
        if (!gramatica.getVocabulario().isEmpty()
                && !consola.confirmar("Ya hay una gramática cargada. ¿Reemplazarla?")) {
            return;
        }

        System.out.println("\n--- Ingreso de G = (V, T, S, P) ---");
        System.out.println("Cada símbolo es UN carácter; sepárelos con comas.");

        repetirHastaValido(() -> gramatica.definirVocabulario(
                ParserEntrada.parsearSimbolos(
                        consola.leerLinea("Vocabulario V (ej: S, A, a, b): "))));

        repetirHastaValido(() -> gramatica.definirTerminales(
                ParserEntrada.parsearSimbolos(
                        consola.leerLinea("Terminales T (ej: a, b): "))));

        repetirHastaValido(() -> gramatica.definirSimboloInicial(
                leerSimbolo("Símbolo inicial S: ")));

        System.out.println("\nProducciones, una por línea. Formato: S -> aSb | ab");
        System.out.println("Cadena vacía: lambda. Línea vacía para terminar.");
        while (true) {
            String linea = consola.leerLinea("P> ");
            if (linea.isEmpty()) {
                if (gramatica.getProducciones().isEmpty()) {
                    System.out.println("Debe ingresar al menos una producción.");
                    continue;
                }
                break;
            }
            try {
                agregarDesdeTexto(linea);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("\nGramática registrada:");
        System.out.println(gramatica);
    }

    // ---------------------- Opción 2: modificación ----------------------

    private void menuModificar() {
        if (gramatica.getVocabulario().isEmpty()) {
            System.out.println("Primero ingrese una gramática (opción 1).");
            return;
        }
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- Modificar gramática ---");
            System.out.println("1. Agregar símbolo al vocabulario");
            System.out.println("2. Eliminar símbolo del vocabulario");
            System.out.println("3. Cambiar símbolo inicial");
            System.out.println("4. Agregar producción(es)");
            System.out.println("5. Modificar una producción");
            System.out.println("6. Eliminar una producción");
            System.out.println("7. Mostrar gramática");
            System.out.println("0. Volver");
            int opcion = consola.leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> agregarSimbolo();
                    case 2 -> eliminarSimbolo();
                    case 3 -> gramatica.definirSimboloInicial(leerSimbolo("Nuevo símbolo inicial: "));
                    case 4 -> agregarDesdeTexto(consola.leerLinea("Producción (ej: S -> aSb | ab): "));
                    case 5 -> modificarProduccion();
                    case 6 -> eliminarProduccion();
                    case 7 -> mostrarGramatica();
                    case 0 -> volver = true;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void agregarSimbolo() {
        char simbolo = leerSimbolo("Nuevo símbolo: ");
        boolean esTerminal = consola.confirmar("¿Es terminal?");
        gramatica.agregarSimbolo(simbolo, esTerminal);
        System.out.println("Símbolo '" + simbolo + "' agregado.");
    }

    private void eliminarSimbolo() {
        char simbolo = leerSimbolo("Símbolo a eliminar: ");
        if (!consola.confirmar("También se eliminarán las producciones que lo usen. ¿Continuar?")) {
            return;
        }
        int borradas = gramatica.eliminarSimbolo(simbolo);
        System.out.println("Símbolo eliminado. Producciones eliminadas: " + borradas);
    }

    private void modificarProduccion() {
        if (gramatica.getProducciones().isEmpty()) {
            System.out.println("No hay producciones para modificar.");
            return;
        }
        listarProducciones();
        int numero = consola.leerEntero("Número de la producción a modificar: ");
        String linea = consola.leerLinea("Nueva producción (una sola alternativa, ej: S -> aSb): ");
        List<Produccion> nuevas = ParserEntrada.parsearProducciones(linea);
        if (nuevas.size() != 1) {
            throw new IllegalArgumentException("Ingrese una sola alternativa (sin '|').");
        }
        Produccion nueva = nuevas.get(0);
        gramatica.reemplazarProduccion(numero - 1, nueva.getIzquierda(), nueva.getDerecha());
        System.out.println("Producción modificada.");
    }

    private void eliminarProduccion() {
        if (gramatica.getProducciones().isEmpty()) {
            System.out.println("No hay producciones para eliminar.");
            return;
        }
        listarProducciones();
        int numero = consola.leerEntero("Número de la producción a eliminar: ");
        Produccion borrada = gramatica.eliminarProduccion(numero - 1);
        System.out.println("Eliminada: " + borrada);
    }

    // ---------------------- Opción 3: mostrar ----------------------

    private void mostrarGramatica() {
        if (gramatica.getVocabulario().isEmpty()) {
            System.out.println("Aún no hay una gramática ingresada.");
            return;
        }
        System.out.println();
        System.out.println(gramatica);
        if (!gramatica.estaCompleta()) {
            System.out.println("(Aviso: la gramática está incompleta: falta T, S o producciones.)");
        }
    }

    // ---------------------- Opción 4: pertenencia (punto 2) ----------------------

    private void verificarFrase() {
        if (!gramaticaLista()) {
            return;
        }
        String frase = consola.leerLinea("Frase a verificar (ej: aabbcc; cadena vacía: lambda): ")
                .replaceAll("\\s+", "");
        if (frase.equalsIgnoreCase(Produccion.LAMBDA) || frase.equals("λ") || frase.equals("ε")) {
            frase = "";
        }
        String mostrada = frase.isEmpty() ? Produccion.LAMBDA : frase;

        try {
            VerificadorPertenencia.Resultado r = verificador.verificar(gramatica, frase);
            switch (r.veredicto()) {
                case PERTENECE -> {
                    System.out.println("\nLa frase \"" + mostrada + "\" SÍ pertenece a la gramática.");
                    System.out.println("Derivación: " + formatearDerivacion(r.derivacion()));
                }
                case NO_PERTENECE ->
                    System.out.println("\nLa frase \"" + mostrada + "\" NO pertenece a la gramática.");
                case INDETERMINADO -> {
                    System.out.println("\nNo se pudo determinar si \"" + mostrada + "\" pertenece.");
                    System.out.println(r.detalle());
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private String formatearDerivacion(List<String> formas) {
        List<String> texto = new ArrayList<>();
        for (String f : formas) {
            texto.add(f.isEmpty() ? Produccion.LAMBDA : f);
        }
        return String.join(" => ", texto);
    }

    // ---------------------- Opción 5: generar frases (punto 3) ----------------------

    private void generarFrases() {
        if (!gramaticaLista()) {
            return;
        }
        int cantidad = consola.leerEntero("¿Cuántas frases generar? (ej: 10): ");
        int longitud = consola.leerEntero("Longitud máxima de las formas intermedias (ej: 20): ");
        if (cantidad <= 0 || longitud <= 0) {
            System.out.println("Ambos valores deben ser mayores que cero.");
            return;
        }

        GeneradorFrases.Resultado r = generador.generar(gramatica, cantidad, longitud);

        System.out.println("\nFrases generadas (" + r.frases().size() + "):");
        for (int i = 0; i < r.frases().size(); i++) {
            String f = r.frases().get(i);
            System.out.println("  " + (i + 1) + ") " + (f.isEmpty() ? Produccion.LAMBDA : f));
        }
        if (r.llegoAlLimite()) {
            System.out.println("\n*** LÍMITE ALCANZADO: " + r.motivo());
        } else {
            System.out.println("\nSe generaron las " + cantidad + " frases solicitadas.");
        }
    }

    // ---------------------- Utilidades ----------------------

    private boolean gramaticaLista() {
        if (!gramatica.estaCompleta()) {
            System.out.println("Primero ingrese una gramática completa (opción 1).");
            return false;
        }
        return true;
    }

    private void listarProducciones() {
        List<Produccion> lista = gramatica.getProducciones();
        for (int i = 0; i < lista.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + lista.get(i));
        }
    }

    private void agregarDesdeTexto(String linea) {
        for (Produccion p : ParserEntrada.parsearProducciones(linea)) {
            gramatica.agregarProduccion(p.getIzquierda(), p.getDerecha());
            System.out.println("  + " + p);
        }
    }

    private char leerSimbolo(String mensaje) {
        String texto = consola.leerLinea(mensaje);
        if (texto.length() != 1) {
            throw new IllegalArgumentException("Debe ingresar exactamente un carácter.");
        }
        return texto.charAt(0);
    }

    /** Repite la acción hasta que no lance IllegalArgumentException. */
    private void repetirHastaValido(Runnable accion) {
        while (true) {
            try {
                accion.run();
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage() + " Intente de nuevo.");
            }
        }
    }
}