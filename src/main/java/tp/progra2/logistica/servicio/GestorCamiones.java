package tp.progra2.logistica.servicio;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import tp.progra2.logistica.modelo.Paquete;

// Esta clase centraliza la administracion de varios camiones.
public class GestorCamiones {

    // Este mapa permite recuperar un camion por su ID en tiempo promedio O(1).
    private final Map<String, Camion> camiones;

    // Este constructor crea un gestor inicialmente vacio.
    public GestorCamiones() {
        // Se usa LinkedHashMap para conservar el orden de alta y mejorar la lectura en consola.
        this.camiones = new LinkedHashMap<>();
    }

    // Este metodo registra un camion nuevo o devuelve el existente si ya estaba dado de alta.
    public Camion registrarCamion(String idCamion) {
        // Si el ID es invalido, no se continua.
        if (idCamion == null || idCamion.isBlank()) {
            throw new IllegalArgumentException("El ID del camion es obligatorio.");
        }

        // computeIfAbsent evita duplicados y simplifica la creacion.
        return camiones.computeIfAbsent(idCamion, Camion::new);
    }

    // Este metodo busca un camion por su ID.
    public Camion obtenerCamion(String idCamion) {
        // Se consulta el mapa por clave.
        Camion camion = camiones.get(idCamion);

        // Si no existe, se informa claramente.
        if (camion == null) {
            throw new IllegalArgumentException("No existe un camion con ID " + idCamion + ".");
        }

        // Se devuelve la instancia encontrada.
        return camion;
    }

    // Este metodo carga un paquete en el camion indicado.
    public void cargarPaquete(String idCamion, Paquete<?> paquete) {
        // Se busca el camion y se delega la operacion de carga.
        obtenerCamion(idCamion).cargarPaquete(paquete);
    }

    // Este metodo deshace la ultima carga del camion indicado.
    public Paquete<?> deshacerUltimaCarga(String idCamion) {
        // Se busca el camion y se desapila su ultimo paquete.
        return obtenerCamion(idCamion).deshacerUltimaCarga();
    }

    // Este metodo devuelve todos los camiones registrados.
    public Collection<Camion> listarCamiones() {
        // Se expone la vista de valores del mapa.
        return camiones.values();
    }
}
