package tp.progra2.logistica.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tp.progra2.logistica.modelo.Deposito;

// Esta clase traduce el archivo JSON de depositos y rutas a objetos Java del dominio.
public class RedLogisticaJsonLoader {

    // Este parser simple se reutiliza para leer el archivo JSON.
    private final JsonParserSimple parser = new JsonParserSimple();

    // Este metodo carga la red logistica desde el path indicado.
    public DatosRedLogistica cargar(Path path) throws IOException {
        // Se lee el archivo completo como texto.
        String contenido = Files.readString(path);

        // Se parsea la raiz del documento.
        Map<String, Object> raiz = asObject(parser.parse(contenido), "La raiz de la red debe ser un objeto JSON.");

        // Esta lista guardara los depositos construidos.
        List<Deposito> depositos = new ArrayList<>();

        // Esta lista guardara las rutas entre depositos.
        List<ConexionRuta> rutas = new ArrayList<>();

        // Este conjunto evita duplicar rutas si el JSON declara conexiones en ambos sentidos.
        Set<String> rutasDeclaradas = new HashSet<>();

        // Se acepta tambien la clave con tilde que aparece en el ejemplo del enunciado.
        Object depositosJson = obtenerCampoObligatorio(raiz, "depositos debe ser un arreglo.", "depositos",
                "dep\u00f3sitos");

        // Se leen todos los depositos declarados.
        for (Object item : asArray(depositosJson, "depositos debe ser un arreglo.")) {
            // Cada deposito debe venir como objeto.
            Map<String, Object> depositoJson = asObject(item, "Cada deposito debe ser un objeto.");

            // Se crea el deposito concreto y se agrega a la lista.
            Deposito deposito = construirDeposito(depositoJson);
            depositos.add(deposito);

            // Si el deposito incluye conexiones como en el ejemplo del PDF, se transforman en rutas.
            agregarConexionesDesdeDeposito(depositoJson, deposito.getId(), rutas, rutasDeclaradas);
        }

        // Se leen las rutas declaradas si el archivo las incluye.
        Object rutasJson = obtenerCampo(raiz, "rutas");
        if (rutasJson != null) {
            for (Object item : asArray(rutasJson, "rutas debe ser un arreglo.")) {
                // Cada ruta debe venir como objeto.
                Map<String, Object> rutaJson = asObject(item, "Cada ruta debe ser un objeto.");

                // Se construye y agrega la ruta.
                agregarRutaUnica(rutas, rutasDeclaradas,
                        asInt(rutaJson.get("origen"), "Cada ruta debe tener un origen numerico."),
                        asInt(rutaJson.get("destino"), "Cada ruta debe tener un destino numerico."),
                        asDouble(obtenerCampoObligatorio(rutaJson, "Cada ruta debe tener una distancia numerica.",
                                "distanciaKm", "distancia"),
                                "Cada ruta debe tener una distancia numerica."));
            }
        }

        // Se devuelve la estructura completa de red logistica.
        return new DatosRedLogistica(depositos, rutas);
    }

    // Este metodo crea un Deposito a partir del mapa parseado desde JSON.
    private Deposito construirDeposito(Map<String, Object> depositoJson) {
        // Se leen los campos basicos del deposito.
        int id = asInt(depositoJson.get("id"), "Cada deposito debe tener un id numerico.");
        String nombre = asString(depositoJson.get("nombre"), "Cada deposito debe tener un nombre.");

        // El PDF usa "auditado" en el ejemplo; el modelo interno lo llama "visitado".
        Object visitadoJson = obtenerCampo(depositoJson, "visitado", "auditado");
        boolean visitado = false;

        if (visitadoJson != null) {
            visitado = asBoolean(visitadoJson, "visitado/auditado debe ser booleano.");
        }

        // Si hay fecha, se parsea; si no hay, se deja null.
        LocalDateTime fechaUltimaAuditoria = null;

        // Solo se intenta parsear la fecha si el campo existe y no es null.
        Object fechaJson = obtenerCampo(depositoJson, "fechaUltimaAuditoria");
        if (fechaJson != null) {
            fechaUltimaAuditoria = LocalDateTime.parse(
                    asString(fechaJson, "fechaUltimaAuditoria debe ser texto ISO-8601."));
        }

        // Se devuelve el deposito ya construido.
        return new Deposito(id, nombre, visitado, fechaUltimaAuditoria);
    }

    // Este metodo lee conexiones embebidas dentro de cada deposito, como sugiere el PDF.
    private void agregarConexionesDesdeDeposito(Map<String, Object> depositoJson, int origen, List<ConexionRuta> rutas,
            Set<String> rutasDeclaradas) {
        // Si no hay conexiones embebidas, no se agrega ninguna ruta.
        Object conexionesJson = obtenerCampo(depositoJson, "conexiones");

        if (conexionesJson == null) {
            return;
        }

        // Cada conexion puede ser un ID destino o un objeto con destino/distancia.
        for (Object item : asArray(conexionesJson, "conexiones debe ser un arreglo.")) {
            if (item instanceof Number numero) {
                agregarRutaUnica(rutas, rutasDeclaradas, origen, numero.intValue(), 1.0);
                continue;
            }

            Map<String, Object> conexionJson = asObject(item, "Cada conexion debe ser un numero u objeto.");
            int destino = asInt(obtenerCampoObligatorio(conexionJson, "Cada conexion debe indicar destino numerico.",
                    "destino", "id"), "Cada conexion debe indicar destino numerico.");
            Object distanciaJson = obtenerCampo(conexionJson, "distanciaKm", "distancia");
            double distanciaKm = distanciaJson == null ? 1.0
                    : asDouble(distanciaJson, "La distancia de la conexion debe ser numerica.");

            agregarRutaUnica(rutas, rutasDeclaradas, origen, destino, distanciaKm);
        }
    }

    // Este metodo agrega una ruta una sola vez, tratandola como bidireccional.
    private void agregarRutaUnica(List<ConexionRuta> rutas, Set<String> rutasDeclaradas, int origen, int destino,
            double distanciaKm) {
        // Se normaliza el par para que 20-50 y 50-20 representen la misma ruta.
        String clave = claveRuta(origen, destino);

        if (rutasDeclaradas.add(clave)) {
            rutas.add(new ConexionRuta(origen, destino, distanciaKm));
        }
    }

    // Este metodo construye la clave unica de una ruta bidireccional.
    private String claveRuta(int origen, int destino) {
        int menor = Math.min(origen, destino);
        int mayor = Math.max(origen, destino);

        return menor + "-" + mayor;
    }

    // Este helper obtiene el primer campo disponible entre varias claves posibles.
    private Object obtenerCampo(Map<String, Object> mapa, String... claves) {
        for (String clave : claves) {
            if (mapa.containsKey(clave)) {
                return mapa.get(clave);
            }
        }

        return null;
    }

    // Este helper obtiene un campo requerido aceptando alias de nombres.
    private Object obtenerCampoObligatorio(Map<String, Object> mapa, String mensaje, String... claves) {
        Object valor = obtenerCampo(mapa, claves);

        if (valor == null) {
            throw new IllegalArgumentException(mensaje);
        }

        return valor;
    }

    // Este metodo valida que el valor sea un objeto JSON.
    private Map<String, Object> asObject(Object value, String message) {
        // Si el valor no es un mapa, la estructura JSON no coincide con lo esperado.
        if (!(value instanceof Map<?, ?> mapaCrudo)) {
            throw new IllegalArgumentException(message);
        }

        // Se crea un mapa tipado para no exponer comodines.
        Map<String, Object> resultado = new LinkedHashMap<>();

        // Se copian los pares asegurando claves String.
        for (Map.Entry<?, ?> entrada : mapaCrudo.entrySet()) {
            resultado.put(String.valueOf(entrada.getKey()), entrada.getValue());
        }

        // Se devuelve el mapa tipado.
        return resultado;
    }

    // Este metodo valida que el valor sea un arreglo JSON.
    private List<Object> asArray(Object value, String message) {
        // Si el valor no es una lista, la estructura no coincide.
        if (!(value instanceof List<?> lista)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve una copia tipada a Object.
        return new ArrayList<>(lista);
    }

    // Este metodo valida que el valor sea texto.
    private String asString(Object value, String message) {
        // Solo se aceptan strings reales.
        if (!(value instanceof String texto)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve el texto leido.
        return texto;
    }

    // Este metodo convierte un valor numerico a entero.
    private int asInt(Object value, String message) {
        // Solo se aceptan instancias de Number.
        if (!(value instanceof Number numero)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve el valor convertido a int.
        return numero.intValue();
    }

    // Este metodo convierte un valor numerico a double.
    private double asDouble(Object value, String message) {
        // Solo se aceptan instancias de Number.
        if (!(value instanceof Number numero)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve el valor convertido a double.
        return numero.doubleValue();
    }

    // Este metodo convierte un valor a boolean.
    private boolean asBoolean(Object value, String message) {
        // Solo se aceptan instancias de Boolean.
        if (!(value instanceof Boolean bool)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve el boolean real.
        return bool;
    }
}
