package tp.progra2.logistica.tda;

import java.util.NoSuchElementException;

// Esta implementacion manual de pila usa nodos enlazados para mantener O(1) en el tope.
public class PilaEnlazada<T> {

    // Este nodo interno guarda el dato y la referencia al siguiente nodo.
    private static final class Nodo<T> {

        // Este campo guarda el valor almacenado.
        private final T dato;

        // Este campo apunta al siguiente nodo de la pila.
        private final Nodo<T> siguiente;

        // Este constructor crea un nodo listo para usarse en la pila.
        private Nodo(T dato, Nodo<T> siguiente) {
            // Se guarda el dato recibido.
            this.dato = dato;

            // Se guarda la referencia al siguiente nodo.
            this.siguiente = siguiente;
        }
    }

    // Este campo apunta al nodo tope de la pila.
    private Nodo<T> tope;

    // Este campo lleva la cantidad de elementos actual.
    private int tamanio;

    // Este metodo apila un elemento en O(1).
    public void apilar(T elemento) {
        // Se crea un nuevo nodo cuyo siguiente es el tope actual.
        tope = new Nodo<>(elemento, tope);

        // Se incrementa el contador de elementos.
        tamanio++;
    }

    // Este metodo desapila el tope en O(1).
    public T desapilar() {
        // Si la pila esta vacia, no hay elemento para devolver.
        if (estaVacia()) {
            throw new NoSuchElementException("La pila esta vacia.");
        }

        // Se guarda el dato del tope para devolverlo luego.
        T dato = tope.dato;

        // Se mueve el tope al siguiente nodo.
        tope = tope.siguiente;

        // Se decrementa el contador de elementos.
        tamanio--;

        // Se devuelve el elemento que estaba arriba de todo.
        return dato;
    }

    // Este metodo permite mirar el tope sin modificar la estructura.
    public T verTope() {
        // Si la pila esta vacia, no existe tope para mostrar.
        if (estaVacia()) {
            throw new NoSuchElementException("La pila esta vacia.");
        }

        // Se devuelve directamente el dato del nodo tope.
        return tope.dato;
    }

    // Este metodo informa si la pila no tiene elementos.
    public boolean estaVacia() {
        // La pila esta vacia si no hay nodo tope.
        return tope == null;
    }

    // Este metodo devuelve la cantidad de elementos actuales.
    public int tamanio() {
        // Se devuelve el contador mantenido por la estructura.
        return tamanio;
    }
}
