import ui.MenuPrincipal;

public class Main {
    // entrypoint. SE mantiene minimo a proposito:
    // toda la logica vive en otras clases, y Main solo
    // inicia el menu principal. Esto permite que Main
    // sea reemplazado por otra clase que use la logica
    public static void main(String[] args) {
        new MenuPrincipal().iniciar();
    }
}
