package tp.progra2.logistica.tda;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

// Esta implementacion manual de cola de prioridad usa un heap binario almacenado en un ArrayList.
public class ColaPrioridadBinaria<T> {

    // Este comparador define que elemento tiene mayor prioridad.
    private final Comparator<T> comparador;

    // Esta lista guarda el heap binario.
    private final List<T> heap;

    // Este constructor recibe el comparador y prepara la estructura.
    public ColaPrioridadBinaria(Comparator<T> comparador) {
        // El comparador es obligatorio para decidir prioridades.
        if (comparador == null) {
            throw new IllegalArgumentException("El comparador es obligatorio.");
        }

        // Se guarda el comparador recibido.
        this.comparador = comparador;

        // Se crea la lista que almacenara el heap.
        this.heap = new ArrayList<>();
    }

    // Este metodo inserta un elemento en O(log n).
    public void encolar(T elemento) {
        // Se agrega el elemento al final del heap.
        heap.add(elemento);

        // Se restaura la propiedad de heap subiendo el nuevo elemento.
        siftUp(heap.size() - 1);
    }

    // Este metodo devuelve y elimina el elemento de mayor prioridad en O(log n).
    public T desencolar() {
        // Si la estructura esta vacia, no hay elemento para devolver.
        if (estaVacia()) {
            throw new NoSuchElementException("La cola de prioridad esta vacia.");
        }

        // Se guarda el elemento con mayor prioridad, que siempre esta en la posicion 0.
        T primero = heap.get(0);

        // Se toma el ultimo elemento para moverlo a la raiz.
        T ultimo = heap.remove(heap.size() - 1);

        // Si luego de quitar el ultimo aun quedan elementos, se reacomoda el heap.
        if (!heap.isEmpty()) {
            // El ultimo elemento pasa temporalmente a la raiz.
            heap.set(0, ultimo);

            // Se restaura la propiedad de heap bajando la nueva raiz.
            siftDown(0);
        }

        // Se devuelve el elemento originalmente prioritario.
        return primero;
    }

    // Este metodo permite ver el primero sin eliminarlo en O(1).
    public T verPrimero() {
        // Si no hay elementos, no se puede consultar la raiz.
        if (estaVacia()) {
            throw new NoSuchElementException("La cola de prioridad esta vacia.");
        }

        // Se devuelve el elemento de la raiz.
        return heap.get(0);
    }

    // Este metodo informa si la estructura esta vacia.
    public boolean estaVacia() {
        // La cola esta vacia si el heap no tiene elementos.
        return heap.isEmpty();
    }

    // Este metodo devuelve la cantidad de elementos actuales.
    public int tamanio() {
        // Se devuelve el tamano actual de la lista interna.
        return heap.size();
    }

    // Este metodo devuelve una vista de los elementos actualmente en la cola.
    public List<T> elementos() {
        // Se devuelve una copia para proteger el heap interno.
        return List.copyOf(heap);
    }

    // Este metodo privado sube un elemento hasta ubicarlo correctamente.
    private void siftUp(int indice) {
        // Mientras exista padre y el hijo tenga mayor prioridad, se intercambian.
        while (indice > 0) {
            // Se calcula el indice del padre segun la formula del heap binario.
            int padre = (indice - 1) / 2;

            // Si el hijo no supera al padre, la propiedad ya se cumple.
            if (comparador.compare(heap.get(indice), heap.get(padre)) <= 0) {
                break;
            }

            // Se intercambian ambos elementos.
            intercambiar(indice, padre);

            // Se sigue evaluando desde la nueva posicion del elemento.
            indice = padre;
        }
    }

    // Este metodo privado baja un elemento hasta ubicarlo correctamente.
    private void siftDown(int indice) {
        // Se calcula una sola vez el tamano actual para el recorrido.
        int ultimoIndice = heap.size() - 1;

        // Se repite mientras exista al menos un hijo.
        while (true) {
            // Se calcula el indice del hijo izquierdo.
            int izquierdo = (indice * 2) + 1;

            // Se calcula el indice del hijo derecho.
            int derecho = izquierdo + 1;

            // Si no existe hijo izquierdo, ya no hay nada que bajar.
            if (izquierdo > ultimoIndice) {
                break;
            }

            // Se asume primero que el mejor hijo es el izquierdo.
            int mejorHijo = izquierdo;

            // Si existe derecho y tiene mayor prioridad que el izquierdo, se elige el derecho.
            if (derecho <= ultimoIndice
                    && comparador.compare(heap.get(derecho), heap.get(izquierdo)) > 0) {
                mejorHijo = derecho;
            }

            // Si el nodo actual ya es mejor o igual que su mejor hijo, el heap esta ordenado.
            if (comparador.compare(heap.get(indice), heap.get(mejorHijo)) >= 0) {
                break;
            }

            // Se intercambia el nodo actual con su mejor hijo.
            intercambiar(indice, mejorHijo);

            // Se continua desde la nueva posicion del elemento.
            indice = mejorHijo;
        }
    }

    // Este metodo privado intercambia dos posiciones del heap.
    private void intercambiar(int i, int j) {
        // Se guarda temporalmente el elemento de la primera posicion.
        T temporal = heap.get(i);

        // La primera posicion pasa a contener el elemento de la segunda.
        heap.set(i, heap.get(j));

        // La segunda posicion pasa a contener el elemento temporal original.
        heap.set(j, temporal);
    }
}
