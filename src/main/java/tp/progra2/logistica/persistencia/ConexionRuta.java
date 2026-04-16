package tp.progra2.logistica.persistencia;

// Esta clase representa una conexion entre dos depositos leida desde JSON.
public class ConexionRuta {

    // Este campo guarda el ID del deposito origen.
    private final int origen;

    // Este campo guarda el ID del deposito destino.
    private final int destino;

    // Este campo guarda la distancia asociada a la ruta.
    private final double distanciaKm;

    // Este constructor crea una conexion valida.
    public ConexionRuta(int origen, int destino, double distanciaKm) {
        // Se guarda el origen recibido.
        this.origen = origen;

        // Se guarda el destino recibido.
        this.destino = destino;

        // Se guarda la distancia recibida.
        this.distanciaKm = distanciaKm;
    }

    // Este getter devuelve el origen.
    public int getOrigen() {
        return origen;
    }

    // Este getter devuelve el destino.
    public int getDestino() {
        return destino;
    }

    // Este getter devuelve la distancia.
    public double getDistanciaKm() {
        return distanciaKm;
    }
}
