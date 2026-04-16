package tp.progra2.logistica.modelo.contenido;

// Esta clase modela contenido de tipo electronica.
public class Electronica implements ContenidoTransportable {

    // Esta variable guarda el nombre o detalle del producto electronico.
    private final String descripcion;

    // Esta variable guarda el valor declarado para seguro o control interno.
    private final double valorDeclarado;

    // Este constructor crea una instancia valida de contenido electronico.
    public Electronica(String descripcion, double valorDeclarado) {
        // Si la descripcion llega vacia, se corta la ejecucion porque el dato es obligatorio.
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripcion de la electronica es obligatoria.");
        }

        // Si el valor declarado es negativo, tambien se rechaza porque no tiene sentido de negocio.
        if (valorDeclarado < 0) {
            throw new IllegalArgumentException("El valor declarado no puede ser negativo.");
        }

        // Se guarda la descripcion recibida.
        this.descripcion = descripcion;

        // Se guarda el valor declarado recibido.
        this.valorDeclarado = valorDeclarado;
    }

    // Este getter devuelve la descripcion del producto.
    public String getDescripcion() {
        return descripcion;
    }

    // Este getter devuelve el valor declarado del producto.
    public double getValorDeclarado() {
        return valorDeclarado;
    }

    @Override
    public String descripcionCorta() {
        // Se arma un texto corto y legible para menus y listados.
        return "Electronica: " + descripcion + " ($" + valorDeclarado + ")";
    }

    @Override
    public String toString() {
        // Se reutiliza el mismo resumen corto para simplificar la lectura.
        return descripcionCorta();
    }
}
