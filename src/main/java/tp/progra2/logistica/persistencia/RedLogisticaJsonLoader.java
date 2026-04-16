package tp.progra2.logistica.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

        // Se leen todos los depositos declarados.
        for (Object item : asArray(raiz.get("depositos"), "depositos debe ser un arreglo.")) {
            // Cada deposito debe venir como objeto.
            Map<String, Object> depositoJson = asObject(item, "Cada deposito debe ser un objeto.");

            // Se crea el deposito concreto y se agrega a la lista.
            depositos.add(construirDeposito(depositoJson));
        }

        // Se leen las rutas declaradas si el archivo las incluye.
        if (raiz.containsKey("rutas")) {
            for (Object item : asArray(raiz.get("rutas"), "rutas debe ser un arreglo.")) {
                // Cada ruta debe venir como objeto.
                Map<String, Object> rutaJson = asObject(item, "Cada ruta debe ser un objeto.");

                // Se construye y agrega la ruta.
                rutas.add(new ConexionRuta(
                        asInt(rutaJson.get("origen"), "Cada ruta debe tener un origen numerico."),
                        asInt(rutaJson.get("destino"), "Cada ruta debe tener un destino numerico."),
                        asDouble(rutaJson.get("distanciaKm"), "Cada ruta debe tener una distancia numerica.")));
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
        boolean visitado = asBoolean(depositoJson.getOrDefault("visitado", Boolean.FALSE),
                "visitado debe ser booleano.");

        // Si hay fecha, se parsea; si no hay, se deja null.
        LocalDateTime fechaUltimaAuditoria = null;

        // Solo se intenta parsear la fecha si el campo existe y no es null.
        if (depositoJson.containsKey("fechaUltimaAuditoria") && depositoJson.get("fechaUltimaAuditoria") != null) {
            fechaUltimaAuditoria = LocalDateTime.parse(asString(depositoJson.get("fechaUltimaAuditoria"),
                    "fechaUltimaAuditoria debe ser texto ISO-8601."));
        }

        // Se devuelve el deposito ya construido.
        return new Deposito(id, nombre, visitado, fechaUltimaAuditoria);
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
