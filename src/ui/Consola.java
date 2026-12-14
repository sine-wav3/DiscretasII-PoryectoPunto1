package ui;

import java.util.Scanner;

/** Pequeño envoltorio de Scanner para leer datos por consola. 
 * centralizar la lecutura aqui evita repetir validaciones
 * en el menu y permite cambiar la fuente de entrada en un solo lugar
 * si se desea
*/
public class Consola {

    
    // el unico scanner para el programa. Crea varios System.in
    // puede perder datos y bufer de entrada 
    // final porque nunca se reasigna
    private final Scanner scanner = new Scanner(System.in);

    public String leerLinea(String mensaje) {
        // print sin salto de linea 
        // para que el usuario escriba en la misma linea
        System.out.print(mensaje);
        // nextLine lee la linea completa (con espacios); trim quita
        // espacios sobrantes 
        return scanner.nextLine().trim();

    }


    public int leerEntero(String mensaje) {
        // se repite hasta obtener un numero valida asi el 
        // programa no se cae 
        // si el usuario escribe letras donde espera un numero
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
        /// toLowerCase para aceptar "S" o "s" o "Si" o "sí"
        // cualquier otra respuesta = no
        String r = leerLinea(mensaje + " (s/n): ").toLowerCase();
        return r.equals("s") || r.equals("si") || r.equals("sí");
    }
}