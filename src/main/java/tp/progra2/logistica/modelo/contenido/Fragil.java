package tp.progra2.logistica.modelo.contenido;

// Esta clase modela contenido que requiere cuidado especial.
public class Fragil implements ContenidoTransportable {

    // Esta variable identifica lo que se esta transportando.
    private final String descripcion;

    // Esta variable resume el nivel de cuidado o proteccion requerido.
    private final String nivelCuidado;

    // Este constructor crea una instancia de contenido fragil.
    public Fragil(String descripcion, String nivelCuidado) {
        // La descripcion es obligatoria para reconocer el contenido.
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripcion del contenido fragil es obligatoria.");
        }

        // El nivel de cuidado tambien es obligatorio para que el dato tenga sentido logistico.
        if (nivelCuidado == null || nivelCuidado.isBlank()) {
            throw new IllegalArgumentException("El nivel de cuidado es obligatorio.");
        }

        // Se guarda la descripcion validada.
        this.descripcion = descripcion;

        // Se guarda el nivel de cuidado validado.
        this.nivelCuidado = nivelCuidado;
    }

    // Este getter devuelve la descripcion del contenido.
    public String getDescripcion() {
        return descripcion;
    }

    // Este getter devuelve el nivel de cuidado indicado.
    public String getNivelCuidado() {
        return nivelCuidado;
    }

    @Override
    public String descripcionCorta() {
        // Se arma un texto corto para mostrar el tipo y el cuidado requerido.
        return "Fragil: " + descripcion + " (cuidado " + nivelCuidado + ")";
    }

    @Override
    public String toString() {
        // Se reutiliza el mismo resumen para facilitar la impresion.
        return descripcionCorta();
    }
}
