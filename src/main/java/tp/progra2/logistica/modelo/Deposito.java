package tp.progra2.logistica.modelo;

import java.time.LocalDateTime;

// Esta clase representa un deposito dentro del ABB y tambien dentro del grafo de rutas.
public class Deposito {

    // Este campo guarda el ID numerico que se usa como clave del ABB.
    private final int id;

    // Este campo guarda el nombre descriptivo del deposito.
    private final String nombre;

    // Este campo indica si el deposito fue visitado durante la ultima auditoria ejecutada.
    private boolean visitado;

    // Este campo guarda la fecha de la ultima auditoria conocida.
    private LocalDateTime fechaUltimaAuditoria;

    // Este constructor crea un deposito con todos sus datos importantes.
    public Deposito(int id, String nombre, boolean visitado, LocalDateTime fechaUltimaAuditoria) {
        // El ID debe ser positivo para mantener un criterio de negocio simple.
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del deposito debe ser positivo.");
        }

        // El nombre es obligatorio para poder identificar el deposito en reportes.
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del deposito es obligatorio.");
        }

        // Se guarda el ID validado.
        this.id = id;

        // Se guarda el nombre validado.
        this.nombre = nombre;

        // Se guarda el estado visitado recibido.
        this.visitado = visitado;

        // Se guarda la fecha de ultima auditoria, que puede ser nula si nunca fue auditado.
        this.fechaUltimaAuditoria = fechaUltimaAuditoria;
    }

    // Este getter devuelve el ID del deposito.
    public int getId() {
        return id;
    }

    // Este getter devuelve el nombre del deposito.
    public String getNombre() {
        return nombre;
    }

    // Este getter devuelve si fue marcado como visitado en la auditoria actual.
    public boolean isVisitado() {
        return visitado;
    }

    // Este getter devuelve la fecha de la ultima auditoria registrada.
    public LocalDateTime getFechaUltimaAuditoria() {
        return fechaUltimaAuditoria;
    }

    // Este metodo devuelve si el deposito necesita ser auditado segun la regla de 30 dias.
    public boolean requiereAuditoria(LocalDateTime fechaReferencia) {
        // Si nunca hubo auditoria previa, se requiere auditarlo.
        if (fechaUltimaAuditoria == null) {
            return true;
        }

        // Se calcula el limite de 30 dias hacia atras.
        LocalDateTime limite = fechaReferencia.minusDays(30);

        // Si la ultima auditoria es anterior al limite, se requiere nueva auditoria.
        return fechaUltimaAuditoria.isBefore(limite);
    }

    // Este metodo marca al deposito como visitado y actualiza su fecha de auditoria.
    public void marcarComoVisitado(LocalDateTime fechaAuditoria) {
        // Se activa la bandera de visitado.
        this.visitado = true;

        // Se actualiza la fecha de la auditoria con el momento recibido.
        this.fechaUltimaAuditoria = fechaAuditoria;
    }

    // Este metodo limpia la marca de visitado cuando no corresponde auditarlo en la corrida actual.
    public void limpiarVisitaActual() {
        // Se deja la bandera en falso para reflejar que no fue visitado ahora.
        this.visitado = false;
    }

    @Override
    public String toString() {
        // Se arma una salida clara para depuracion y reportes.
        return "Deposito{id="
                + id
                + ", nombre='"
                + nombre
                + "', visitado="
                + visitado
                + ", fechaUltimaAuditoria="
                + fechaUltimaAuditoria
                + "}";
    }
}
