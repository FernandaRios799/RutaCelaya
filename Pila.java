import java.util.ArrayList;
import java.util.List;

/**
 * Pila (LIFO) implementada con nodos enlazados.
 * Se usa en el "Deshacer": la ultima accion hecha es la primera en revertirse.
 */
public class Pila<T> {

    private static class Nodo<T> {
        private final T dato;
        private final Nodo<T> abajo;

        private Nodo(T dato, Nodo<T> abajo) {
            this.dato = dato;
            this.abajo = abajo;
        }
    }

    private Nodo<T> tope;
    private int tamanio;

    public Pila() {
        tope = null;
        tamanio = 0;
    }

    public void push(T dato) {
        tope = new Nodo<>(dato, tope);
        tamanio++;
    }

    public T pop() {
        if (estaVacia()) {
            return null;
        }

        T dato = tope.dato;
        tope = tope.abajo;
        tamanio--;
        return dato;
    }

    public T peek() {
        return estaVacia() ? null : tope.dato;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public void vaciar() {
        tope = null;
        tamanio = 0;
    }

    // Del tope hacia el fondo (la accion mas reciente primero).
    public List<T> aLista() {
        List<T> lista = new ArrayList<>();
        Nodo<T> actual = tope;

        while (actual != null) {
            lista.add(actual.dato);
            actual = actual.abajo;
        }

        return lista;
    }
}
