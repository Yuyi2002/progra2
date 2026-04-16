package tp.progra2.logistica.modelo.contenido;

import java.time.LocalDate;

// Esta clase modela contenido perecedero o alimenticio.
public class Alimento implements ContenidoTransportable {

    // Esta variable guarda una descripcion simple del alimento.
    private final String descripcion;

    // Esta variable guarda la fecha de vencimiento para control logistico.
    private final LocalDate fechaVencimiento;

    // Este constructor crea un contenido de tipo alimento.
    public Alimento(String descripcion, LocalDate fechaVencimiento) {
        // La descripcion se exige para poder identificar el producto.
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripcion del alimento es obligatoria.");
        }

        // La fecha tambien es obligatoria porque este tipo de contenido la necesita.
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria.");
        }

        // Se guarda la descripcion validada.
        this.descripcion = descripcion;

        // Se guarda la fecha validada.
        this.fechaVencimiento = fechaVencimiento;
    }

    // Este getter devuelve la descripcion del alimento.
    public String getDescripcion() {
        return descripcion;
    }

    // Este getter devuelve la fecha de vencimiento.
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    @Override
    public String descripcionCorta() {
        // Se construye un resumen claro para mostrar en consola.
        return "Alimento: " + descripcion + " (vence " + fechaVencimiento + ")";
    }

    @Override
    public String toString() {
        // Se devuelve el mismo resumen corto para simplificar el debug.
        return descripcionCorta();
    }
}
