package tp.progra2.logistica.servicio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.tda.ColaPrioridadBinaria;

// Esta clase modela el centro de distribucion que procesa primero paquetes prioritarios.
public class CentroDistribucion {

    // Esta clase interna envuelve al paquete para poder conservar tambien el orden de llegada.
    private static final class EntradaCentro {

        // Este campo guarda el paquete real.
        private final Paquete<?> paquete;

        // Este campo guarda el orden de llegada para desempatar paquetes de igual prioridad.
        private final long ordenLlegada;

        // Este constructor crea una entrada completa.
        private EntradaCentro(Paquete<?> paquete, long ordenLlegada) {
            // Se guarda el paquete recibido.
            this.paquete = paquete;

            // Se guarda el orden de llegada recibido.
            this.ordenLlegada = ordenLlegada;
        }

        // Este metodo resume la prioridad pedida por la consigna.
        private int prioridad() {
            // Los paquetes prioritarios valen 2 para ganar frente a los estandar.
            return paquete.esPrioritario() ? 2 : 1;
        }
    }

    // Esta cola de prioridad mantiene el siguiente paquete a procesar.
    private final ColaPrioridadBinaria<EntradaCentro> cola;

    // Este contador crece con cada llegada para preservar FIFO dentro de la misma prioridad.
    private long secuenciaActual;

    // Este constructor prepara el centro de distribucion.
    public CentroDistribucion() {
        // Se define el comparador de prioridad principal y de desempate.
        Comparator<EntradaCentro> comparador = (a, b) -> {
            // Primero se compara la prioridad logistica del paquete.
            int comparacionPrioridad = Integer.compare(a.prioridad(), b.prioridad());

            // Si las prioridades son distintas, se devuelve esa comparacion.
            if (comparacionPrioridad != 0) {
                return comparacionPrioridad;
            }

            // Si la prioridad es la misma, gana el paquete que llego antes.
            return Long.compare(b.ordenLlegada, a.ordenLlegada);
        };

        // Se crea la cola de prioridad usando ese criterio.
        this.cola = new ColaPrioridadBinaria<>(comparador);
    }

    // Este metodo recibe un paquete para que el centro lo procese mas adelante.
    public void recibirPaquete(Paquete<?> paquete) {
        // Un paquete nulo no se puede encolar.
        if (paquete == null) {
            throw new IllegalArgumentException("No se puede recibir un paquete nulo.");
        }

        // Se envuelve el paquete junto con su orden de llegada y se encola.
        cola.encolar(new EntradaCentro(paquete, secuenciaActual++));
    }

    // Este metodo procesa y devuelve el siguiente paquete segun la prioridad.
    public Paquete<?> procesarSiguientePaquete() {
        // Se desencola la entrada mas prioritaria y se devuelve su paquete.
        return cola.desencolar().paquete;
    }

    // Este metodo permite ver el proximo paquete a procesar sin quitarlo.
    public Paquete<?> verSiguientePaquete() {
        // Se consulta la primera entrada del heap y se devuelve su paquete.
        return cola.verPrimero().paquete;
    }

    // Este metodo informa si no quedan paquetes pendientes.
    public boolean estaVacio() {
        // Se delega la consulta a la cola de prioridad.
        return cola.estaVacia();
    }

    // Este metodo devuelve la cantidad de paquetes pendientes.
    public int cantidadPendientes() {
        // Se devuelve el tamano actual del heap.
        return cola.tamanio();
    }

    // Este metodo lista los paquetes que estan pendientes en el centro y demorados.
    public List<Paquete<?>> listarPaquetesPendientesDemorados() {
        List<Paquete<?>> resultado = new ArrayList<>();

        for (EntradaCentro entrada : cola.elementos()) {
            if (entrada.paquete.getMinutosIngreso() > 30) {
                resultado.add(entrada.paquete);
            }
        }

        resultado.sort(Comparator.comparingInt((Paquete<?> paquete) -> paquete.getMinutosIngreso()).reversed()
                .thenComparing(Paquete::getId));

        return resultado;
    }
}
