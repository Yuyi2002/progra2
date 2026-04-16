package tp.progra2.logistica.persistencia;

import java.util.List;

import tp.progra2.logistica.modelo.Paquete;

// Esta clase agrupa los datos cargados desde inventario.json.
public class DatosInventario {

    // Esta lista guarda los IDs de camiones sugeridos por el archivo.
    private final List<String> camiones;

    // Esta lista guarda los paquetes cargados desde el archivo.
    private final List<Paquete<?>> paquetes;

    // Este constructor crea una estructura inmutable de inventario inicial.
    public DatosInventario(List<String> camiones, List<Paquete<?>> paquetes) {
        // Se copia la lista de camiones para proteger el estado interno.
        this.camiones = List.copyOf(camiones);

        // Se copia la lista de paquetes para proteger el estado interno.
        this.paquetes = List.copyOf(paquetes);
    }

    // Este getter devuelve los IDs de camiones cargados desde JSON.
    public List<String> getCamiones() {
        return camiones;
    }

    // Este getter devuelve los paquetes cargados desde JSON.
    public List<Paquete<?>> getPaquetes() {
        return paquetes;
    }
}
