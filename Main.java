public class Main {

    public static void main(String[] args) {
        new MenuPrincipal().iniciar();
    }

    // Se conserva para que MainFX (JavaFX) pueda seguir usandolo.
    static void cargarRutas(SistemaRutasTDA sistema) {
        DatosIniciales.cargar(sistema);
    }
}
