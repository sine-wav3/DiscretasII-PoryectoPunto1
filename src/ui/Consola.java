package ui;

import java.util.Scanner;

/** Pequeño envoltorio de Scanner para leer datos por consola. */
public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    public String leerLinea(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    public int leerEntero(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    public boolean confirmar(String mensaje) {
        String r = leerLinea(mensaje + " (s/n): ").toLowerCase();
        return r.equals("s") || r.equals("si") || r.equals("sí");
    }
}