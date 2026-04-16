package tp.progra2.logistica.tda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import tp.progra2.logistica.modelo.ResultadoRutaMinima;

// Esta clase modela la red de depositos como un grafo con lista de adyacencia.
public class GrafoDepositos {

    // Esta clase interna representa una arista hacia otro deposito.
    private static final class Arista {

        // Este campo guarda el ID del deposito destino.
        private final int destino;

        // Este campo guarda la distancia de la ruta.
        private final double distanciaKm;

        // Este constructor crea una arista simple.
        private Arista(int destino, double distanciaKm) {
            // Se guarda el destino indicado.
            this.destino = destino;

            // Se guarda la distancia indicada.
            this.distanciaKm = distanciaKm;
        }
    }

    // Esta clase interna representa un estado tentativo para Dijkstra.
    private static final class CaminoTentativo {

        // Este campo guarda el deposito actual del estado.
        private final int depositoId;

        // Este campo guarda la distancia acumulada hasta ese deposito.
        private final double distanciaAcumulada;

        // Este constructor crea un estado tentativo.
        private CaminoTentativo(int depositoId, double distanciaAcumulada) {
            // Se guarda el ID del deposito actual.
            this.depositoId = depositoId;

            // Se guarda la distancia acumulada actual.
            this.distanciaAcumulada = distanciaAcumulada;
        }
    }

    // Este mapa guarda la lista de conexiones salientes de cada deposito.
    private final Map<Integer, List<Arista>> adyacencias;

    // Este constructor crea un grafo inicialmente vacio.
    public GrafoDepositos() {
        // Se usa LinkedHashMap para conservar el orden de carga y facilitar el debug.
        this.adyacencias = new LinkedHashMap<>();
    }

    // Este metodo asegura que un deposito exista como vertice del grafo.
    public void agregarDeposito(int depositoId) {
        // El ID debe ser positivo para respetar el dominio del problema.
        if (depositoId <= 0) {
            throw new IllegalArgumentException("El ID del deposito debe ser positivo.");
        }

        // Si no existe, se crea una lista vacia de adyacencias.
        adyacencias.computeIfAbsent(depositoId, clave -> new ArrayList<>());
    }

    // Este metodo conecta dos depositos en ambos sentidos con una distancia dada.
    public void conectarBidireccional(int origen, int destino, double distanciaKm) {
        // La distancia debe ser positiva.
        if (distanciaKm <= 0) {
            throw new IllegalArgumentException("La distancia debe ser mayor a cero.");
        }

        // Se asegura la existencia del vertice de origen.
        agregarDeposito(origen);

        // Se asegura la existencia del vertice de destino.
        agregarDeposito(destino);

        // Se agrega la arista desde origen hacia destino.
        adyacencias.get(origen).add(new Arista(destino, distanciaKm));

        // Se agrega la arista inversa porque la ruta se considera bidireccional.
        adyacencias.get(destino).add(new Arista(origen, distanciaKm));
    }

    // Este metodo calcula la ruta minima entre dos depositos usando Dijkstra.
    public ResultadoRutaMinima calcularRutaMinima(int origen, int destino) {
        // Ambos depositos deben existir en el grafo.
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new IllegalArgumentException("Ambos depositos deben existir en el grafo.");
        }

        // Este mapa guarda la mejor distancia conocida para cada deposito.
        Map<Integer, Double> distancias = new HashMap<>();

        // Este mapa guarda el predecesor usado para reconstruir el camino.
        Map<Integer, Integer> anteriores = new HashMap<>();

        // Este conjunto marca los vertices ya cerrados por Dijkstra.
        Set<Integer> visitados = new HashSet<>();

        // Se inicializan todas las distancias como infinito.
        for (Integer depositoId : adyacencias.keySet()) {
            distancias.put(depositoId, Double.POSITIVE_INFINITY);
        }

        // La distancia del origen a si mismo es cero.
        distancias.put(origen, 0.0);

        // Este heap actua como cola de prioridad minima usando un comparador invertido.
        ColaPrioridadBinaria<CaminoTentativo> pendientes = new ColaPrioridadBinaria<>(
                (a, b) -> Double.compare(b.distanciaAcumulada, a.distanciaAcumulada));

        // Se inserta el origen como primer estado a procesar.
        pendientes.encolar(new CaminoTentativo(origen, 0.0));

        // Se procesa mientras queden vertices pendientes.
        while (!pendientes.estaVacia()) {
            // Se toma el estado con menor distancia acumulada.
            CaminoTentativo actual = pendientes.desencolar();

            // Si el vertice ya estaba cerrado, se lo ignora.
            if (visitados.contains(actual.depositoId)) {
                continue;
            }

            // Se marca el vertice como visitado.
            visitados.add(actual.depositoId);

            // Si se llego al destino, se puede cortar antes.
            if (actual.depositoId == destino) {
                break;
            }

            // Se revisa cada arista saliente del deposito actual.
            for (Arista arista : adyacencias.get(actual.depositoId)) {
                // Si el vecino ya fue cerrado, no hace falta relajarlo.
                if (visitados.contains(arista.destino)) {
                    continue;
                }

                // Se calcula la nueva distancia candidata pasando por el nodo actual.
                double nuevaDistancia = distancias.get(actual.depositoId) + arista.distanciaKm;

                // Si la nueva distancia mejora la conocida, se actualizan ambas tablas.
                if (nuevaDistancia < distancias.get(arista.destino)) {
                    distancias.put(arista.destino, nuevaDistancia);
                    anteriores.put(arista.destino, actual.depositoId);
                    pendientes.encolar(new CaminoTentativo(arista.destino, nuevaDistancia));
                }
            }
        }

        // Si el destino sigue en infinito, significa que no existe camino.
        if (Double.isInfinite(distancias.get(destino))) {
            return new ResultadoRutaMinima(List.of(), Double.POSITIVE_INFINITY, false);
        }

        // Se reconstruye el camino desde el destino hacia atras.
        List<Integer> camino = new ArrayList<>();

        // Se comienza desde el destino.
        Integer pasoActual = destino;

        // Se siguen los anteriores hasta llegar al origen.
        while (pasoActual != null) {
            camino.add(pasoActual);
            pasoActual = anteriores.get(pasoActual);
        }

        // Como se reconstruyo de atras hacia adelante, ahora se invierte.
        Collections.reverse(camino);

        // Se devuelve el resultado completo.
        return new ResultadoRutaMinima(camino, distancias.get(destino), true);
    }

    // Este metodo devuelve una vista legible de las conexiones actuales.
    public Map<Integer, List<String>> listarConexiones() {
        // Este mapa se arma solo para mostrar informacion en consola o tests.
        Map<Integer, List<String>> resultado = new LinkedHashMap<>();

        // Se recorre cada vertice junto a sus aristas salientes.
        for (Map.Entry<Integer, List<Arista>> entrada : adyacencias.entrySet()) {
            // Esta lista guardara las conexiones formateadas del vertice actual.
            List<String> conexiones = new ArrayList<>();

            // Se transforma cada arista en un texto legible.
            for (Arista arista : entrada.getValue()) {
                conexiones.add(arista.destino + " (" + arista.distanciaKm + " km)");
            }

            // Se guarda la lista de conexiones del vertice actual.
            resultado.put(entrada.getKey(), conexiones);
        }

        // Se devuelve el mapa formateado.
        return resultado;
    }
}
