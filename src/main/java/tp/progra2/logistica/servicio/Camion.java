package tp.progra2.logistica.servicio;

import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.tda.PilaEnlazada;

// Esta clase representa un camion cuya carga interna sigue una politica LIFO.
public class Camion {

    // Este campo guarda el identificador del camion.
    private final String id;

    // Esta pila representa la carga del camion.
    private final PilaEnlazada<Paquete<?>> carga;

    // Este constructor crea un camion vacio listo para recibir paquetes.
    public Camion(String id) {
        // El ID es obligatorio para poder distinguir los camiones.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El ID del camion es obligatorio.");
        }

        // Se guarda el identificador validado.
        this.id = id;

        // Se crea la pila que modela la carga interna del camion.
        this.carga = new PilaEnlazada<>();
    }

    // Este getter devuelve el ID del camion.
    public String getId() {
        return id;
    }

    // Esta operacion carga un paquete en O(1) porque apila directamente en el tope.
    public void cargarPaquete(Paquete<?> paquete) {
        // Un paquete nulo no puede cargarse.
        if (paquete == null) {
            throw new IllegalArgumentException("No se puede cargar un paquete nulo.");
        }

        // Se apila el paquete en el tope de la carga.
        carga.apilar(paquete);
    }

    // Esta operacion deshace la ultima carga en O(1).
    public Paquete<?> deshacerUltimaCarga() {
        // Se desapila el ultimo paquete cargado.
        return carga.desapilar();
    }

    // Esta operacion descarga el siguiente paquete segun el orden LIFO.
    public Paquete<?> descargarSiguientePaquete() {
        // Se reutiliza la misma logica de desapilado.
        return carga.desapilar();
    }

    // Esta operacion permite ver el paquete ubicado arriba de todo.
    public Paquete<?> verProximoADescargar() {
        // Se consulta el tope actual de la pila.
        return carga.verTope();
    }

    // Este metodo devuelve si el camion no tiene paquetes.
    public boolean estaVacio() {
        // Se delega la consulta a la pila subyacente.
        return carga.estaVacia();
    }

    // Este metodo devuelve cuantas cargas tiene el camion.
    public int cantidadPaquetes() {
        // Se delega la consulta al contador de la pila.
        return carga.tamanio();
    }

    @Override
    public String toString() {
        // Se arma un texto util para menus y reportes.
        return "Camion{id='" + id + "', cantidadPaquetes=" + cantidadPaquetes() + "}";
    }
}
