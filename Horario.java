/**
 * Utilidades para trabajar con horas en formato HH:mm.
 * Las horas se manejan internamente como minutos desde la medianoche.
 */
public class Horario {

    private Horario() {
    }

    // Convierte "07:30" a 450. Devuelve -1 si el texto no es valido.
    public static int parsear(String texto) {

        if (texto == null) {
            return -1;
        }

        String t = texto.trim();

        if (!t.matches("\\d{1,2}:\\d{2}")) {
            return -1;
        }

        String[] partes = t.split(":");
        int horas = Integer.parseInt(partes[0]);
        int minutos = Integer.parseInt(partes[1]);

        if (horas > 23 || minutos > 59) {
            return -1;
        }

        return horas * 60 + minutos;
    }

    // Convierte minutos desde medianoche a "HH:mm" (da la vuelta pasando de 24 h).
    public static String formatear(double minutos) {
        int total = (int) Math.round(minutos) % 1440;
        return String.format("%02d:%02d", total / 60, total % 60);
    }
}
