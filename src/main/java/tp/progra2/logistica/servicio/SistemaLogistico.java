package tp.progra2.logistica.servicio;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tp.progra2.logistica.modelo.Deposito;
import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.modelo.ResultadoRutaMinima;
import tp.progra2.logistica.persistencia.DatosInventario;
import tp.progra2.logistica.persistencia.DatosRedLogistica;
import tp.progra2.logistica.persistencia.InventarioJsonLoader;
import tp.progra2.logistica.persistencia.RedLogisticaJsonLoader;
import tp.progra2.logistica.tda.ArbolBinarioDepositos;
import tp.progra2.logistica.tda.GrafoDepositos;

// Esta clase centraliza el estado y las operaciones del sistema de gestion logistica.
public class SistemaLogistico {

    // Este mapa guarda todos los paquetes cargados en memoria y permite buscarlos por ID.
    private Map<String, Paquete<?>> inventario;

    // Este servicio administra todos los camiones.
    private GestorCamiones gestorCamiones;

    // Este servicio administra la cola prioritaria del centro.
    private CentroDistribucion centroDistribucion;

    // Esta estructura guarda los depositos en forma de ABB.
    private ArbolBinarioDepositos arbolDepositos;

    // Esta estructura guarda las conexiones entre depositos.
    private GrafoDepositos grafoDepositos;

    // Este constructor crea un sistema vacio pero listo para usarse.
    public SistemaLogistico() {
        // Se inicializa el modulo de inventario, camiones y centro.
        reiniciarInventarioYCamiones();

        // Se inicializa el modulo de depositos y rutas.
        reiniciarRedLogistica();
    }

    // Este metodo reinicia la parte de paquetes, camiones y centro de distribucion.
    private void reiniciarInventarioYCamiones() {
        // Se crea un mapa ordenado para mantener el orden de carga.
        this.inventario = new LinkedHashMap<>();

        // Se crea un gestor de camiones vacio.
        this.gestorCamiones = new GestorCamiones();

        // Se crea un centro de distribucion vacio.
        this.centroDistribucion = new CentroDistribucion();
    }

    // Este metodo reinicia la parte de depositos y rutas.
    private void reiniciarRedLogistica() {
        // Se crea un ABB vacio.
        this.arbolDepositos = new ArbolBinarioDepositos();

        // Se crea un grafo vacio.
        this.grafoDepositos = new GrafoDepositos();
    }

    // Este metodo registra manualmente un paquete en el inventario.
    public void registrarPaquete(Paquete<?> paquete) {
        // El paquete no puede ser nulo.
        if (paquete == null) {
            throw new IllegalArgumentException("El paquete es obligatorio.");
        }

        // Si el ID ya existe, se evita sobrescribir informacion.
        if (inventario.containsKey(paquete.getId())) {
            throw new IllegalArgumentException("Ya existe un paquete con ID " + paquete.getId() + ".");
        }

        // Se guarda el paquete en el inventario.
        inventario.put(paquete.getId(), paquete);
    }

    // Este metodo devuelve un paquete buscandolo por ID.
    public Paquete<?> buscarPaquete(String idPaquete) {
        // Se consulta el mapa del inventario.
        Paquete<?> paquete = inventario.get(idPaquete);

        // Si no existe, se informa claramente.
        if (paquete == null) {
            throw new IllegalArgumentException("No existe un paquete con ID " + idPaquete + ".");
        }

        // Se devuelve el paquete encontrado.
        return paquete;
    }

    // Este metodo devuelve todos los paquetes actualmente registrados.
    public List<Paquete<?>> listarPaquetes() {
        // Se devuelve una copia de los valores para no exponer el mapa interno.
        return new ArrayList<>(inventario.values());
    }

    // Este metodo registra un camion nuevo.
    public Camion registrarCamion(String idCamion) {
        // Se delega la creacion al gestor de camiones.
        return gestorCamiones.registrarCamion(idCamion);
    }

    // Este metodo devuelve los camiones cargados actualmente.
    public List<Camion> listarCamiones() {
        // Se copia la coleccion a una lista para simplificar el uso desde el menu.
        return new ArrayList<>(gestorCamiones.listarCamiones());
    }

    // Este metodo carga un paquete ya existente dentro de un camion.
    public void cargarPaqueteEnCamion(String idCamion, String idPaquete) {
        // Se garantiza que el camion exista.
        gestorCamiones.registrarCamion(idCamion);

        // Se busca el paquete por ID y se delega la carga al gestor.
        gestorCamiones.cargarPaquete(idCamion, buscarPaquete(idPaquete));
    }

    // Este metodo deshace la ultima carga del camion indicado.
    public Paquete<?> deshacerUltimaCargaCamion(String idCamion) {
        // Se delega la operacion al gestor.
        return gestorCamiones.deshacerUltimaCarga(idCamion);
    }

    // Este metodo descarga el siguiente paquete del camion indicado.
    public Paquete<?> descargarSiguienteDelCamion(String idCamion) {
        // Se delega la operacion al camion concreto.
        return gestorCamiones.obtenerCamion(idCamion).descargarSiguientePaquete();
    }

    // Este metodo permite ingresar un paquete al centro de distribucion.
    public void ingresarPaqueteAlCentro(String idPaquete) {
        // Se busca el paquete y se encola en el centro.
        centroDistribucion.recibirPaquete(buscarPaquete(idPaquete));
    }

    // Este metodo procesa el siguiente paquete del centro.
    public Paquete<?> procesarSiguientePaqueteDelCentro() {
        // Se delega la seleccion al centro de distribucion.
        return centroDistribucion.procesarSiguientePaquete();
    }

    // Este metodo lista los paquetes pendientes demorados en el centro.
    public List<Paquete<?>> listarPaquetesPendientesDemoradosCentro() {
        return centroDistribucion.listarPaquetesPendientesDemorados();
    }

    // Este metodo carga el inventario inicial desde un archivo JSON.
    public DatosInventario cargarInventarioDesdeJson(Path path) throws IOException {
        // Se crea el loader especifico de inventario.
        InventarioJsonLoader loader = new InventarioJsonLoader();

        // Se leen los datos desde disco.
        DatosInventario datos = loader.cargar(path);

        // Se reinicia este modulo para evitar duplicados o estados mezclados.
        reiniciarInventarioYCamiones();

        // Se registran todos los camiones sugeridos por el archivo.
        for (String camionId : datos.getCamiones()) {
            registrarCamion(camionId);
        }

        // Se registran todos los paquetes del archivo.
        for (Paquete<?> paquete : datos.getPaquetes()) {
            registrarPaquete(paquete);
        }

        // Se devuelve lo cargado para que el menu pueda informar resultados.
        return datos;
    }

    // Este metodo carga la red de depositos y rutas desde un archivo JSON.
    public DatosRedLogistica cargarRedDesdeJson(Path path) throws IOException {
        // Se crea el loader especifico de red logistica.
        RedLogisticaJsonLoader loader = new RedLogisticaJsonLoader();

        // Se leen los datos desde disco.
        DatosRedLogistica datos = loader.cargar(path);

        // Se reinicia este modulo para evitar estados mezclados.
        reiniciarRedLogistica();

        // Se insertan todos los depositos tanto en el ABB como en el grafo.
        for (Deposito deposito : datos.getDepositos()) {
            arbolDepositos.insertar(deposito);
            grafoDepositos.agregarDeposito(deposito.getId());
        }

        // Se agregan todas las rutas bidireccionales al grafo.
        for (tp.progra2.logistica.persistencia.ConexionRuta ruta : datos.getRutas()) {
            grafoDepositos.conectarBidireccional(ruta.getOrigen(), ruta.getDestino(), ruta.getDistanciaKm());
        }

        // Se devuelve la estructura cargada.
        return datos;
    }

    // Este metodo ejecuta la auditoria de depositos segun la fecha indicada.
    public List<Deposito> auditarDepositos(LocalDateTime fechaReferencia) {
        // Se delega la logica al ABB.
        return arbolDepositos.auditarDepositosPendientes(fechaReferencia);
    }

    // Este metodo devuelve los depositos de un nivel especifico.
    public List<Deposito> obtenerDepositosEnNivel(int nivel) {
        // Se delega la consulta al ABB.
        return arbolDepositos.obtenerDepositosEnNivel(nivel);
    }

    // Este metodo devuelve todos los depositos ordenados por ID.
    public List<Deposito> listarDepositosOrdenados() {
        // Se delega la consulta al recorrido inorder del ABB.
        return arbolDepositos.listarOrdenadosPorId();
    }

    // Este metodo calcula la ruta minima entre dos depositos.
    public ResultadoRutaMinima calcularRutaMinima(int origen, int destino) {
        // Se delega el algoritmo al grafo.
        return grafoDepositos.calcularRutaMinima(origen, destino);
    }

    // Este metodo devuelve un resumen textual del estado actual del sistema.
    public String resumenEstado() {
        // Se crea un builder para ir armando el texto final.
        StringBuilder resumen = new StringBuilder();

        // Se informa la cantidad de paquetes registrados.
        resumen.append("Paquetes registrados: ").append(inventario.size()).append(System.lineSeparator());

        // Se informa la cantidad de camiones registrados.
        resumen.append("Camiones registrados: ").append(listarCamiones().size()).append(System.lineSeparator());

        // Se informa cuantas cargas esperan en el centro.
        resumen.append("Pendientes en centro: ").append(centroDistribucion.cantidadPendientes())
                .append(System.lineSeparator());

        // Se informa la cantidad de depositos cargados en el ABB.
        resumen.append("Depositos cargados: ").append(listarDepositosOrdenados().size()).append(System.lineSeparator());

        // Se informa la altura del arbol para fines academicos.
        resumen.append("Altura del ABB: ").append(arbolDepositos.altura()).append(System.lineSeparator());

        // Se devuelve el texto final.
        return resumen.toString();
    }
}
