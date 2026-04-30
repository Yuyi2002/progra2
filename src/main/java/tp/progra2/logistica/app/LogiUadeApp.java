package tp.progra2.logistica.app;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import tp.progra2.logistica.modelo.Deposito;
import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.modelo.ResultadoRutaMinima;
import tp.progra2.logistica.modelo.contenido.Alimento;
import tp.progra2.logistica.modelo.contenido.ContenidoTransportable;
import tp.progra2.logistica.modelo.contenido.Electronica;
import tp.progra2.logistica.modelo.contenido.Fragil;
import tp.progra2.logistica.persistencia.DatosInventario;
import tp.progra2.logistica.persistencia.DatosRedLogistica;
import tp.progra2.logistica.servicio.Camion;
import tp.progra2.logistica.servicio.SistemaLogistico;

// Esta clase contiene el menu por consola para interactuar con todo el sistema.
public class LogiUadeApp {

    // Esta constante apunta al archivo de inventario de ejemplo.
    private static final Path RUTA_INVENTARIO_POR_DEFECTO = Path.of("data", "inventario.json");

    // Esta constante apunta al archivo de depositos y rutas de ejemplo.
    private static final Path RUTA_RED_POR_DEFECTO = Path.of("data", "red-logistica.json");

    // Este scanner permite leer opciones y datos desde la consola.
    private final Scanner scanner;

    // Este servicio concentra toda la logica del sistema.
    private final SistemaLogistico sistema;

    // Este constructor prepara la aplicacion de consola.
    public LogiUadeApp() {
        // Se crea el scanner sobre la entrada estandar.
        this.scanner = new Scanner(System.in);

        // Se crea el sistema logico principal.
        this.sistema = new SistemaLogistico();
    }

    // Este es el punto de entrada del programa.
    public static void main(String[] args) {
        // Se crea la aplicacion y se ejecuta el menu principal.
        new LogiUadeApp().ejecutar();
    }

    // Este metodo mantiene vivo el menu hasta que el usuario decida salir.
    private void ejecutar() {
        // Esta bandera controla la permanencia dentro del bucle principal.
        boolean continuar = true;

        // Se repite hasta que el usuario elija salir.
        while (continuar) {
            try {
                // Se muestra el menu principal en cada iteracion.
                mostrarMenu();

                // Se lee la opcion elegida por el usuario.
                int opcion = leerEntero("Elegir opcion: ");

                // Se resuelve la opcion elegida.
                switch (opcion) {
                    case 1:
                        cargarInventarioDesdeJson();
                        break;
                    case 2:
                        registrarCamionManual();
                        break;
                    case 3:
                        registrarPaqueteManual();
                        break;
                    case 4:
                        cargarPaqueteEnCamion();
                        break;
                    case 5:
                        deshacerUltimaCarga();
                        break;
                    case 6:
                        descargarSiguienteDelCamion();
                        break;
                    case 7:
                        ingresarPaqueteAlCentro();
                        break;
                    case 8:
                        procesarSiguienteDelCentro();
                        break;
                    case 9:
                        listarPaquetesPendientesDemoradosCentro();
                        break;
                    case 10:
                        cargarRedDesdeJson();
                        break;
                    case 11:
                        auditarDepositos();
                        break;
                    case 12:
                        mostrarDepositosPorNivel();
                        break;
                    case 13:
                        calcularRutaMinima();
                        break;
                    case 14:
                        mostrarEstadoDetallado();
                        break;
                    case 0:
                        continuar = false;
                        System.out.println("Fin del programa.");
                        break;
                    default:
                        System.out.println("Opcion invalida. Volve a intentar.");
                }
            } catch (Exception error) {
                // Cualquier error de negocio o entrada se informa sin cerrar el programa.
                System.out.println("Ocurrio un problema: " + error.getMessage());
            }

            // Se deja una linea en blanco para separar mejor cada ciclo del menu.
            System.out.println();
        }
    }

    // Este metodo imprime el menu principal.
    private void mostrarMenu() {
        // Se muestran todas las acciones agrupadas en orden logico.
        System.out.println("==== LogiUADE 2026 ====");
        System.out.println("1. Cargar inventario desde JSON");
        System.out.println("2. Registrar camion manualmente");
        System.out.println("3. Registrar paquete manualmente");
        System.out.println("4. Cargar paquete en camion");
        System.out.println("5. Deshacer ultima carga de camion");
        System.out.println("6. Descargar siguiente paquete de camion");
        System.out.println("7. Ingresar paquete al centro de distribucion");
        System.out.println("8. Procesar siguiente paquete del centro");
        System.out.println("9. Listar paquetes pendientes demorados en el centro");
        System.out.println("10. Cargar red de depositos desde JSON");
        System.out.println("11. Ejecutar auditoria de depositos");
        System.out.println("12. Mostrar depositos por nivel");
        System.out.println("13. Calcular ruta minima entre depositos");
        System.out.println("14. Mostrar estado detallado");
        System.out.println("0. Salir");
    }

    // Esta opcion carga el archivo inventario.json de ejemplo.
    private void cargarInventarioDesdeJson() throws IOException {
        // Se usa la ruta por defecto preparada en la carpeta data.
        DatosInventario datos = sistema.cargarInventarioDesdeJson(RUTA_INVENTARIO_POR_DEFECTO);

        // Se informa el resultado de la carga.
        System.out.println("Inventario cargado correctamente desde " + RUTA_INVENTARIO_POR_DEFECTO + ".");
        System.out.println("Camiones cargados: " + datos.getCamiones().size());
        System.out.println("Paquetes cargados: " + datos.getPaquetes().size());
    }

    // Esta opcion registra un camion manualmente.
    private void registrarCamionManual() {
        // Se pide el identificador al usuario.
        String idCamion = leerTexto("ID del camion: ");

        // Se registra el camion en el sistema.
        Camion camion = sistema.registrarCamion(idCamion);

        // Se informa la creacion o reutilizacion del camion.
        System.out.println("Camion listo: " + camion);
    }

    // Esta opcion crea un paquete desde consola.
    private void registrarPaqueteManual() {
        // Se leen los datos comunes a cualquier paquete.
        String id = leerTexto("ID del paquete: ");
        double peso = leerDouble("Peso en kg: ");
        String destino = leerTexto("Destino: ");
        boolean urgente = leerBooleano("Es urgente? (s/n): ");

        // Se crea el contenido segun el tipo elegido.
        ContenidoTransportable contenido = leerContenidoManual();

        // Se crea el paquete generico con todos sus datos.
        Paquete<ContenidoTransportable> paquete = new Paquete<>(id, peso, destino, urgente, contenido);

        // Se registra el paquete en el sistema.
        sistema.registrarPaquete(paquete);

        // Se informa que el alta fue exitosa.
        System.out.println("Paquete registrado: " + paquete);
    }

    // Este metodo auxiliar crea el contenido concreto que viajara dentro del paquete.
    private ContenidoTransportable leerContenidoManual() {
        // Se muestran los tipos soportados.
        System.out.println("Tipo de contenido:");
        System.out.println("1. Electronica");
        System.out.println("2. Alimento");
        System.out.println("3. Fragil");

        // Se lee la opcion elegida por el usuario.
        int opcion = leerEntero("Elegir tipo: ");

        // Se pide la descripcion base para cualquiera de los tipos.
        String descripcion = leerTexto("Descripcion del contenido: ");

        // Se construye el contenido correspondiente.
        switch (opcion) {
            case 1:
                return new Electronica(descripcion, leerDouble("Valor declarado: "));
            case 2:
                return new Alimento(descripcion, LocalDate.parse(leerTexto("Fecha de vencimiento (AAAA-MM-DD): ")));
            case 3:
                return new Fragil(descripcion, leerTexto("Nivel de cuidado: "));
            default:
                throw new IllegalArgumentException("Tipo de contenido invalido.");
        }
    }

    // Esta opcion carga un paquete existente dentro de un camion.
    private void cargarPaqueteEnCamion() {
        // Se pide el camion y el paquete por ID.
        String idCamion = leerTexto("ID del camion: ");
        String idPaquete = leerTexto("ID del paquete: ");

        // Se ejecuta la carga.
        sistema.cargarPaqueteEnCamion(idCamion, idPaquete);

        // Se informa el resultado.
        System.out.println("Paquete " + idPaquete + " cargado en camion " + idCamion + ".");
    }

    // Esta opcion deshace la ultima carga de un camion.
    private void deshacerUltimaCarga() {
        // Se pide el camion objetivo.
        String idCamion = leerTexto("ID del camion: ");

        // Se ejecuta la operacion LIFO pedida por la consigna.
        Paquete<?> paquete = sistema.deshacerUltimaCargaCamion(idCamion);

        // Se informa que paquete fue removido.
        System.out.println("Se deshizo la ultima carga: " + paquete);
    }

    // Esta opcion descarga el siguiente paquete del camion.
    private void descargarSiguienteDelCamion() {
        // Se pide el camion objetivo.
        String idCamion = leerTexto("ID del camion: ");

        // Se retira el paquete ubicado en el tope.
        Paquete<?> paquete = sistema.descargarSiguienteDelCamion(idCamion);

        // Se informa el paquete descargado.
        System.out.println("Paquete descargado: " + paquete);
    }

    // Esta opcion ingresa un paquete al centro de distribucion.
    private void ingresarPaqueteAlCentro() {
        // Se pide el ID del paquete que debe ingresar.
        String idPaquete = leerTexto("ID del paquete: ");

        // Se encola el paquete en el centro.
        sistema.ingresarPaqueteAlCentro(idPaquete);

        // Se informa el resultado.
        System.out.println("Paquete ingresado al centro de distribucion.");
    }

    // Esta opcion procesa el siguiente paquete segun prioridad.
    private void procesarSiguienteDelCentro() {
        // Se procesa el siguiente paquete del heap.
        Paquete<?> paquete = sistema.procesarSiguientePaqueteDelCentro();

        // Se informa que paquete fue seleccionado.
        System.out.println("Paquete procesado por prioridad: " + paquete);
    }

    // Esta opcion lista los paquetes pendientes demorados en el centro.
    private void listarPaquetesPendientesDemoradosCentro() {
        List<Paquete<?>> retrasados = sistema.listarPaquetesPendientesDemoradosCentro();

        if (retrasados.isEmpty()) {
            System.out.println("No hay paquetes pendientes demorados en el centro.");
            return;
        }

        System.out.println("Paquetes pendientes demorados (> 30 min):");
        for (Paquete<?> paquete : retrasados) {
            System.out.println(" - " + paquete);
        }
    }

    // Esta opcion carga el archivo de depositos y rutas de ejemplo.
    private void cargarRedDesdeJson() throws IOException {
        // Se usa la ruta por defecto preparada en la carpeta data.
        DatosRedLogistica datos = sistema.cargarRedDesdeJson(RUTA_RED_POR_DEFECTO);

        // Se informa el resultado de la carga.
        System.out.println("Red logistica cargada correctamente desde " + RUTA_RED_POR_DEFECTO + ".");
        System.out.println("Depositos cargados: " + datos.getDepositos().size());
        System.out.println("Rutas cargadas: " + datos.getRutas().size());
    }

    // Esta opcion ejecuta la auditoria postorden pedida por la consigna.
    private void auditarDepositos() {
        // Se usa la fecha y hora actual del sistema.
        LocalDateTime fechaReferencia = LocalDateTime.now();

        // Se ejecuta la auditoria sobre el ABB.
        List<Deposito> auditados = sistema.auditarDepositos(fechaReferencia);

        // Se informa cuantos depositos fueron visitados.
        System.out.println("Depositos auditados: " + auditados.size());

        // Se imprime el detalle de cada deposito efectivamente visitado.
        for (Deposito deposito : auditados) {
            System.out.println(" - " + deposito);
        }
    }

    // Esta opcion muestra los depositos que estan exactamente en un nivel dado.
    private void mostrarDepositosPorNivel() {
        // Se pide el nivel buscado.
        int nivel = leerEntero("Nivel del ABB a consultar: ");

        // Se consultan los depositos del nivel.
        List<Deposito> depositos = sistema.obtenerDepositosEnNivel(nivel);

        // Se informa el resultado.
        if (depositos.isEmpty()) {
            System.out.println("No hay depositos en el nivel " + nivel + ".");
            return;
        }

        // Se listan todos los depositos encontrados.
        System.out.println("Depositos en nivel " + nivel + ":");
        for (Deposito deposito : depositos) {
            System.out.println(" - " + deposito);
        }
    }

    // Esta opcion calcula la ruta minima entre dos depositos.
    private void calcularRutaMinima() {
        // Se leen origen y destino.
        int origen = leerEntero("ID del deposito origen: ");
        int destino = leerEntero("ID del deposito destino: ");

        // Se ejecuta Dijkstra sobre el grafo.
        ResultadoRutaMinima resultado = sistema.calcularRutaMinima(origen, destino);

        // Se imprime el resultado completo.
        System.out.println(resultado);
    }

    // Esta opcion imprime un resumen mas detallado del estado de memoria.
    private void mostrarEstadoDetallado() {
        // Primero se imprime el resumen general del sistema.
        System.out.println(sistema.resumenEstado());

        // Luego se listan los paquetes cargados.
        System.out.println("Paquetes:");
        for (Paquete<?> paquete : sistema.listarPaquetes()) {
            System.out.println(" - " + paquete);
        }

        // Luego se listan los camiones cargados.
        System.out.println("Camiones:");
        for (Camion camion : sistema.listarCamiones()) {
            System.out.println(" - " + camion);
        }

        // Finalmente se muestran los depositos ordenados por ID.
        System.out.println("Depositos:");
        for (Deposito deposito : sistema.listarDepositosOrdenados()) {
            System.out.println(" - " + deposito);
        }
    }

    // Este helper pide un entero y repite hasta que el usuario escriba uno valido.
    private int leerEntero(String mensaje) {
        // Se repite hasta obtener un valor correcto.
        while (true) {
            // Se muestra el mensaje indicado.
            System.out.print(mensaje);

            // Se lee toda la linea para evitar problemas con el buffer.
            String linea = scanner.nextLine();

            try {
                // Se intenta convertir el texto a entero.
                return Integer.parseInt(linea);
            } catch (NumberFormatException error) {
                // Si falla, se avisa y se vuelve a pedir.
                System.out.println("Tenes que ingresar un numero entero.");
            }
        }
    }

    // Este helper pide un double y repite hasta que el usuario escriba uno valido.
    private double leerDouble(String mensaje) {
        // Se repite hasta obtener un valor correcto.
        while (true) {
            // Se muestra el mensaje indicado.
            System.out.print(mensaje);

            // Se lee toda la linea para evitar problemas con el buffer.
            String linea = scanner.nextLine();

            try {
                // Se intenta convertir el texto a double.
                return Double.parseDouble(linea);
            } catch (NumberFormatException error) {
                // Si falla, se avisa y se vuelve a pedir.
                System.out.println("Tenes que ingresar un numero decimal valido.");
            }
        }
    }

    // Este helper pide texto no vacio.
    private String leerTexto(String mensaje) {
        // Se repite hasta obtener una cadena util.
        while (true) {
            // Se muestra el mensaje indicado.
            System.out.print(mensaje);

            // Se lee la linea completa.
            String linea = scanner.nextLine().trim();

            // Si la linea tiene contenido, se devuelve.
            if (!linea.isEmpty()) {
                return linea;
            }

            // Si no tenia contenido, se vuelve a pedir.
            System.out.println("El valor no puede quedar vacio.");
        }
    }

    // Este helper interpreta respuestas simples de si o no.
    private boolean leerBooleano(String mensaje) {
        // Se repite hasta obtener una respuesta valida.
        while (true) {
            // Se muestra el mensaje indicado.
            System.out.print(mensaje);

            // Se lee y normaliza la respuesta.
            String linea = scanner.nextLine().trim().toLowerCase();

            // Si el usuario respondio si, se devuelve true.
            if (linea.equals("s") || linea.equals("si")) {
                return true;
            }

            // Si el usuario respondio no, se devuelve false.
            if (linea.equals("n") || linea.equals("no")) {
                return false;
            }

            // Si no fue ninguna respuesta valida, se vuelve a pedir.
            System.out.println("Responder con 's' o 'n'.");
        }
    }
}
