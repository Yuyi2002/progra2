package tp.progra2.logistica.modelo;

import java.util.List;

// Esta clase agrupa el resultado del calculo de una ruta minima entre dos depositos.
public class ResultadoRutaMinima {

    // Este campo guarda la secuencia de IDs que forman el camino encontrado.
    private final List<Integer> camino;

    // Este campo guarda la distancia total acumulada en kilometros.
    private final double distanciaTotal;

    // Este campo indica si realmente se encontro una ruta valida.
    private final boolean encontrada;

    // Este constructor crea un resultado de ruta.
    public ResultadoRutaMinima(List<Integer> camino, double distanciaTotal, boolean encontrada) {
        // Se guarda el camino resultante.
        this.camino = List.copyOf(camino);

        // Se guarda la distancia total calculada.
        this.distanciaTotal = distanciaTotal;

        // Se guarda si hubo o no una ruta encontrada.
        this.encontrada = encontrada;
    }

    // Este getter devuelve el camino resultante.
    public List<Integer> getCamino() {
        return camino;
    }

    // Este getter devuelve la distancia total.
    public double getDistanciaTotal() {
        return distanciaTotal;
    }

    // Este getter devuelve si hubo una solucion valida.
    public boolean isEncontrada() {
        return encontrada;
    }

    @Override
    public String toString() {
        // Si no hay ruta, se informa de manera explicita.
        if (!encontrada) {
            return "No se encontro una ruta entre los depositos indicados.";
        }

        // Si hay ruta, se arma un texto con camino y distancia final.
        return "Ruta minima{camino=" + camino + ", distanciaTotal=" + distanciaTotal + " km}";
    }
}
