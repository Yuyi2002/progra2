package tp.progra2.logistica.modelo;

import tp.progra2.logistica.modelo.contenido.ContenidoTransportable;

// Este TDA generico representa un paquete que puede transportar distintos tipos de contenido.
public class Paquete<T extends ContenidoTransportable> {

    // Este campo identifica univocamente al paquete dentro del sistema.
    private final String id;

    // Este campo guarda el peso del paquete en kilogramos.
    private final double peso;

    // Este campo guarda el destino del envio.
    private final String destino;

    // Este campo indica si el envio fue marcado manualmente como urgente.
    private final boolean urgente;

    // Este campo guarda cuántos minutos hace que el paquete ingresó al sistema.
    private final int minutosIngreso;

    // Este campo guarda el contenido real que viaja dentro del paquete.
    private final T contenido;

    // Este constructor crea un paquete completo y valido con lectura de ingreso en minutos.
    public Paquete(String id, double peso, String destino, boolean urgente, int minutosIngreso, T contenido) {
        // El ID es obligatorio porque la consigna pide un identificador unico.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El ID del paquete es obligatorio.");
        }

        // El peso debe ser mayor a cero porque un paquete no puede pesar cero o negativo.
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso del paquete debe ser mayor a cero.");
        }

        // El destino tambien es obligatorio para el flujo logistico.
        if (destino == null || destino.isBlank()) {
            throw new IllegalArgumentException("El destino del paquete es obligatorio.");
        }

        // Los minutos de ingreso deben ser no negativos.
        if (minutosIngreso < 0) {
            throw new IllegalArgumentException("Los minutos de ingreso deben ser un numero entero no negativo.");
        }

        // El contenido no puede ser nulo porque perderiamos el sentido del generico.
        if (contenido == null) {
            throw new IllegalArgumentException("El contenido del paquete es obligatorio.");
        }

        // Se guarda el ID validado.
        this.id = id;

        // Se guarda el peso validado.
        this.peso = peso;

        // Se guarda el destino validado.
        this.destino = destino;

        // Se guarda si el paquete fue marcado como urgente.
        this.urgente = urgente;

        // Se guarda la cantidad de minutos desde el ingreso al sistema.
        this.minutosIngreso = minutosIngreso;

        // Se guarda el contenido concreto que transporta el paquete.
        this.contenido = contenido;
    }

    // Este constructor antiguo conserva compatibilidad y asume ingreso reciente.
    public Paquete(String id, double peso, String destino, boolean urgente, T contenido) {
        this(id, peso, destino, urgente, 0, contenido);
    }

    // Este getter devuelve el ID unico del paquete.
    public String getId() {
        return id;
    }

    // Este getter devuelve el peso del paquete.
    public double getPeso() {
        return peso;
    }

    // Este getter devuelve el destino del paquete.
    public String getDestino() {
        return destino;
    }

    // Este getter devuelve si el paquete fue marcado como urgente.
    public boolean isUrgente() {
        return urgente;
    }

    // Este getter devuelve los minutos desde el ingreso al sistema.
    public int getMinutosIngreso() {
        return minutosIngreso;
    }

    // Este getter devuelve el contenido tipado del paquete.
    public T getContenido() {
        return contenido;
    }

    // Esta regla encapsula la prioridad pedida por la consigna.
    public boolean esPrioritario() {
        // Un paquete es prioritario si fue marcado urgente o si pesa mas de 50 kg.
        return urgente || peso > 50.0;
    }

    @Override
    public String toString() {
        // Se arma una descripcion completa y clara para consola.
        return "Paquete{id='"
                + id
                + "', peso="
                + peso
                + ", destino='"
                + destino
                + "', urgente="
                + urgente
                + ", minutosIngreso="
                + minutosIngreso
                + ", prioritario="
                + esPrioritario()
                + ", contenido="
                + contenido.descripcionCorta()
                + "}";
    }
}
