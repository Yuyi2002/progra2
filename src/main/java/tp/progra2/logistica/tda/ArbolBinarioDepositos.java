package tp.progra2.logistica.tda;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import tp.progra2.logistica.modelo.Deposito;

// Esta clase implementa manualmente un Arbol Binario de Busqueda para depositos.
public class ArbolBinarioDepositos {

    // Este nodo interno guarda un deposito y sus referencias hijas.
    private static final class Nodo {

        // Este campo guarda el deposito almacenado en el nodo.
        private final Deposito deposito;

        // Este campo cumple la consigna de auditoria directamente dentro del nodo del ABB.
        private boolean visitado;

        // Este campo registra la ultima auditoria conocida para este nodo del ABB.
        private LocalDateTime fechaUltimaAuditoria;

        // Este campo apunta al subarbol izquierdo.
        private Nodo izquierdo;

        // Este campo apunta al subarbol derecho.
        private Nodo derecho;

        // Este constructor crea un nodo hoja.
        private Nodo(Deposito deposito) {
            // Se guarda el deposito recibido.
            this.deposito = deposito;

            // Se copia el estado inicial de auditoria al nodo.
            this.visitado = deposito.isVisitado();

            // Se copia la fecha inicial de auditoria al nodo.
            this.fechaUltimaAuditoria = deposito.getFechaUltimaAuditoria();
        }

        // Este metodo decide si el nodo necesita auditoria segun la regla de 30 dias.
        private boolean requiereAuditoria(LocalDateTime fechaReferencia) {
            // Si no hay fecha previa, el deposito debe auditarse.
            if (fechaUltimaAuditoria == null) {
                return true;
            }

            // Se audita si la ultima fecha quedo fuera de los ultimos 30 dias.
            return fechaUltimaAuditoria.isBefore(fechaReferencia.minusDays(30));
        }

        // Este metodo marca el nodo y mantiene sincronizado el deposito visible.
        private void marcarComoVisitado(LocalDateTime fechaAuditoria) {
            // Se actualiza el estado interno del nodo.
            this.visitado = true;
            this.fechaUltimaAuditoria = fechaAuditoria;

            // Se actualiza tambien el objeto de dominio que se muestra en reportes.
            deposito.marcarComoVisitado(fechaAuditoria);
        }

        // Este metodo limpia la visita de la corrida actual en el nodo y en el deposito.
        private void limpiarVisitaActual() {
            // Se actualiza el estado interno del nodo.
            this.visitado = false;

            // Se actualiza tambien el objeto de dominio que se muestra en reportes.
            deposito.limpiarVisitaActual();
        }
    }

    // Esta referencia apunta a la raiz del ABB.
    private Nodo raiz;

    // Este metodo inserta un deposito respetando la regla del ABB.
    public void insertar(Deposito deposito) {
        // Un deposito nulo no puede insertarse.
        if (deposito == null) {
            throw new IllegalArgumentException("El deposito es obligatorio.");
        }

        // Se delega la insercion al metodo recursivo.
        raiz = insertarRecursivo(raiz, deposito);
    }

    // Este metodo privado inserta recursivamente y devuelve la nueva raiz del subarbol.
    private Nodo insertarRecursivo(Nodo actual, Deposito deposito) {
        // Si el lugar esta vacio, se crea un nuevo nodo y termina la recursion.
        if (actual == null) {
            return new Nodo(deposito);
        }

        // Si el ID es menor, se inserta en el subarbol izquierdo.
        if (deposito.getId() < actual.deposito.getId()) {
            actual.izquierdo = insertarRecursivo(actual.izquierdo, deposito);
            return actual;
        }

        // Si el ID es mayor, se inserta en el subarbol derecho.
        if (deposito.getId() > actual.deposito.getId()) {
            actual.derecho = insertarRecursivo(actual.derecho, deposito);
            return actual;
        }

        // Si el ID ya existe, se rechaza porque la clave del ABB debe ser unica.
        throw new IllegalArgumentException("Ya existe un deposito con ID " + deposito.getId() + ".");
    }

    // Este metodo busca un deposito por su ID.
    public Deposito buscar(int idDeposito) {
        // Se ejecuta la busqueda recursiva desde la raiz.
        Nodo encontrado = buscarRecursivo(raiz, idDeposito);

        // Si no se encontro ningun nodo, se informa el error.
        if (encontrado == null) {
            throw new IllegalArgumentException("No existe un deposito con ID " + idDeposito + ".");
        }

        // Se devuelve el deposito contenido en el nodo.
        return encontrado.deposito;
    }

    // Este metodo privado implementa la busqueda clasica de ABB.
    private Nodo buscarRecursivo(Nodo actual, int idDeposito) {
        // Si se llega a null, significa que el ID no esta en el arbol.
        if (actual == null) {
            return null;
        }

        // Si el ID coincide con el nodo actual, se devuelve ese nodo.
        if (idDeposito == actual.deposito.getId()) {
            return actual;
        }

        // Si el ID buscado es menor, la busqueda sigue por izquierda.
        if (idDeposito < actual.deposito.getId()) {
            return buscarRecursivo(actual.izquierdo, idDeposito);
        }

        // Si no fue menor ni igual, necesariamente sigue por derecha.
        return buscarRecursivo(actual.derecho, idDeposito);
    }

    // Este metodo recorre el arbol en postorden y audita solo los depositos pendientes.
    public List<Deposito> auditarDepositosPendientes(LocalDateTime fechaReferencia) {
        // La fecha es obligatoria para aplicar la regla de 30 dias.
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia es obligatoria.");
        }

        // Esta lista acumulara los depositos efectivamente auditados.
        List<Deposito> auditados = new ArrayList<>();

        // Se ejecuta la auditoria en postorden desde la raiz.
        auditarEnPostOrden(raiz, fechaReferencia, auditados);

        // Se devuelve la lista final de depositos visitados.
        return auditados;
    }

    // Este metodo privado implementa la auditoria postorden: izquierda, derecha y luego nodo actual.
    private void auditarEnPostOrden(Nodo actual, LocalDateTime fechaReferencia, List<Deposito> auditados) {
        // Si el nodo no existe, no hay nada que procesar.
        if (actual == null) {
            return;
        }

        // Primero se audita el subarbol izquierdo.
        auditarEnPostOrden(actual.izquierdo, fechaReferencia, auditados);

        // Luego se audita el subarbol derecho.
        auditarEnPostOrden(actual.derecho, fechaReferencia, auditados);

        // Si el deposito requiere auditoria, se marca y se agrega al resultado.
        if (actual.requiereAuditoria(fechaReferencia)) {
            actual.marcarComoVisitado(fechaReferencia);
            auditados.add(actual.deposito);
            return;
        }

        // Si no requiere auditoria ahora, se limpia la marca de visita actual.
        actual.limpiarVisitaActual();
    }

    // Este metodo devuelve todos los depositos ubicados en un nivel especifico.
    public List<Deposito> obtenerDepositosEnNivel(int nivelBuscado) {
        // El nivel no puede ser negativo.
        if (nivelBuscado < 0) {
            throw new IllegalArgumentException("El nivel no puede ser negativo.");
        }

        // Esta lista acumulara los depositos del nivel pedido.
        List<Deposito> resultado = new ArrayList<>();

        // Se recorre el arbol hasta alcanzar el nivel deseado.
        recolectarNivel(raiz, 0, nivelBuscado, resultado);

        // Se devuelve la lista resultante.
        return resultado;
    }

    // Este metodo privado recorre el arbol y agrega nodos solo cuando alcanza el nivel indicado.
    private void recolectarNivel(Nodo actual, int nivelActual, int nivelBuscado, List<Deposito> resultado) {
        // Si el nodo no existe, se corta la recursion.
        if (actual == null) {
            return;
        }

        // Si se llego al nivel buscado, se agrega el deposito y se termina esta rama.
        if (nivelActual == nivelBuscado) {
            resultado.add(actual.deposito);
            return;
        }

        // Se continua con el subarbol izquierdo aumentando el nivel actual.
        recolectarNivel(actual.izquierdo, nivelActual + 1, nivelBuscado, resultado);

        // Se continua con el subarbol derecho aumentando el nivel actual.
        recolectarNivel(actual.derecho, nivelActual + 1, nivelBuscado, resultado);
    }

    // Este metodo devuelve un recorrido inorder util para mostrar el ABB ordenado por ID.
    public List<Deposito> listarOrdenadosPorId() {
        // Esta lista acumulara el recorrido final.
        List<Deposito> resultado = new ArrayList<>();

        // Se ejecuta el inorder clasico.
        inorder(raiz, resultado);

        // Se devuelve la lista ordenada.
        return resultado;
    }

    // Este metodo privado implementa el recorrido inorder.
    private void inorder(Nodo actual, List<Deposito> resultado) {
        // Si no hay nodo, no se agrega nada.
        if (actual == null) {
            return;
        }

        // Primero se recorre la izquierda.
        inorder(actual.izquierdo, resultado);

        // Luego se agrega el nodo actual.
        resultado.add(actual.deposito);

        // Finalmente se recorre la derecha.
        inorder(actual.derecho, resultado);
    }

    // Este metodo calcula la altura del arbol para reportes o analisis.
    public int altura() {
        // Se delega el calculo a la version recursiva.
        return alturaRecursiva(raiz);
    }

    // Este metodo privado calcula la altura de un subarbol.
    private int alturaRecursiva(Nodo actual) {
        // La altura de un subarbol vacio se define como -1.
        if (actual == null) {
            return -1;
        }

        // Se calcula la altura del subarbol izquierdo.
        int alturaIzquierda = alturaRecursiva(actual.izquierdo);

        // Se calcula la altura del subarbol derecho.
        int alturaDerecha = alturaRecursiva(actual.derecho);

        // Se devuelve la mayor altura mas el nivel del nodo actual.
        return Math.max(alturaIzquierda, alturaDerecha) + 1;
    }
}
