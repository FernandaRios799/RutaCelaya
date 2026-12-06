import java.util.Scanner;


public class Consola {

    private final Scanner scanner;

    public Consola(Scanner scanner) {
        this.scanner = scanner;
    }

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);

        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Se cerro la entrada de datos.");
        }

        return scanner.nextLine().trim();
    }

    public int leerEntero(String mensaje) {
        while (true) {
            String linea = leerTexto(mensaje);

            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Entrada no valida. Escribe un numero entero.");
            }
        }
    }

    public int leerEnteroEnRango(String mensaje, int min, int max) {
        while (true) {
            int valor = leerEntero(mensaje);

            if (valor >= min && valor <= max) {
                return valor;
            }

            System.out.println("Opcion fuera de rango (" + min + " a " + max + ").");
        }
    }

    // Acepta punto o coma como separador decimal.
    public double leerDecimal(String mensaje) {
        while (true) {
            String linea = leerTexto(mensaje).replace(',', '.');

            try {
                double valor = Double.parseDouble(linea);

                if (Double.isFinite(valor) && valor >= 0) {
                    return valor;
                }

                System.out.println("Escribe un numero mayor o igual a cero.");
            } catch (NumberFormatException e) {
                System.out.println("Entrada no valida. Escribe un numero (ej. 2.5).");
            }
        }
    }

    public boolean confirmar(String mensaje) {
        while (true) {
            String r = leerTexto(mensaje + " (s/n): ").toLowerCase();

            if (r.equals("s") || r.equals("si")) {
                return true;
            }

            if (r.equals("n") || r.equals("no")) {
                return false;
            }

            System.out.println("Responde s o n.");
        }
    }

    public void pausa() {
        leerTexto("\nPresiona Enter para continuar...");
    }
}
