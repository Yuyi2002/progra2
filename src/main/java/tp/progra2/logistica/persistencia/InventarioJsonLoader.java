package tp.progra2.logistica.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.modelo.contenido.Alimento;
import tp.progra2.logistica.modelo.contenido.ContenidoTransportable;
import tp.progra2.logistica.modelo.contenido.Electronica;
import tp.progra2.logistica.modelo.contenido.Fragil;

// Esta clase traduce inventario.json a objetos Java del dominio.
public class InventarioJsonLoader {

    // Este parser simple se reutiliza para leer el archivo JSON.
    private final JsonParserSimple parser = new JsonParserSimple();

    // Este metodo carga el inventario inicial desde el path indicado.
    public DatosInventario cargar(Path path) throws IOException {
        // Se lee todo el archivo como texto UTF-8.
        String contenido = Files.readString(path);

        // Se parsea el JSON a su estructura intermedia.
        Map<String, Object> raiz = asObject(parser.parse(contenido), "La raiz del inventario debe ser un objeto JSON.");

        // Esta lista guardara los IDs de camiones sugeridos.
        List<String> camiones = new ArrayList<>();

        // Esta lista guardara los paquetes ya construidos.
        List<Paquete<?>> paquetes = new ArrayList<>();

        // Si el JSON trae camiones, se convierten a String.
        if (raiz.containsKey("camiones")) {
            for (Object item : asArray(raiz.get("camiones"), "camiones debe ser un arreglo.")) {
                // Se soporta tanto un string directo como un objeto con campo id.
                if (item instanceof String texto) {
                    camiones.add(texto);
                    continue;
                }

                // Si viene como objeto, se busca el campo id.
                Map<String, Object> camionJson = asObject(item, "Cada camion debe ser un string o un objeto.");
                camiones.add(asString(camionJson.get("id"), "Cada camion debe tener un id."));
            }
        }

        // Se construyen los paquetes declarados en el archivo.
        for (Object item : asArray(raiz.get("paquetes"), "paquetes debe ser un arreglo.")) {
            // Cada elemento del arreglo debe ser un objeto.
            Map<String, Object> paqueteJson = asObject(item, "Cada paquete debe ser un objeto.");

            // Se crea y se agrega el paquete concreto.
            paquetes.add(construirPaquete(paqueteJson));
        }

        // Se devuelve la estructura final de datos iniciales.
        return new DatosInventario(camiones, paquetes);
    }

    // Este metodo crea un Paquete<?> a partir del mapa parseado desde JSON.
    private Paquete<?> construirPaquete(Map<String, Object> paqueteJson) {
        // Se leen los datos comunes exigidos por la consigna.
        String id = asString(paqueteJson.get("id"), "Cada paquete debe tener un id.");
        double peso = asDouble(paqueteJson.get("peso"), "Cada paquete debe tener un peso numerico.");
        String destino = asString(paqueteJson.get("destino"), "Cada paquete debe tener un destino.");
        boolean urgente = asBoolean(paqueteJson.getOrDefault("urgente", Boolean.FALSE),
                "urgente debe ser booleano.");
        String tipoContenido = asString(paqueteJson.get("tipoContenido"),
                "Cada paquete debe indicar su tipoContenido.");
        String descripcion = asString(paqueteJson.get("descripcion"),
                "Cada paquete debe indicar una descripcion.");

        // Segun el tipo, se construye el contenido concreto.
        ContenidoTransportable contenido = construirContenido(tipoContenido, descripcion, paqueteJson);

        int minutosIngreso = asInt(paqueteJson.getOrDefault("minutosIngreso", 0),
                "minutosIngreso debe ser un numero entero.");

        // Finalmente se crea el paquete generico.
        return new Paquete<>(id, peso, destino, urgente, minutosIngreso, contenido);
    }

    // Este metodo convierte un valor JSON a entero.
    private int asInt(Object value, String message) {
        if (!(value instanceof Number numero)) {
            throw new IllegalArgumentException(message);
        }

        return numero.intValue();
    }

    // Este metodo crea el contenido tipado segun el valor de tipoContenido.
    private ContenidoTransportable construirContenido(String tipoContenido, String descripcion,
            Map<String, Object> paqueteJson) {
        // Se normaliza el texto para comparar sin depender de mayusculas.
        String tipoNormalizado = tipoContenido.trim().toLowerCase();

        // Se resuelve cada tipo soportado por el TP.
        switch (tipoNormalizado) {
            case "electronica":
                return new Electronica(descripcion,
                        asDouble(paqueteJson.getOrDefault("valorDeclarado", 0.0),
                                "valorDeclarado debe ser numerico."));
            case "alimento":
                return new Alimento(descripcion,
                        LocalDate.parse(asString(paqueteJson.get("fechaVencimiento"),
                                "Los alimentos deben tener fechaVencimiento.")));
            case "fragil":
                return new Fragil(descripcion,
                        asString(paqueteJson.getOrDefault("nivelCuidado", "alto"),
                                "nivelCuidado debe ser texto."));
            default:
                throw new IllegalArgumentException("Tipo de contenido no soportado: " + tipoContenido + ".");
        }
    }

    // Este metodo valida que el valor sea un objeto JSON.
    private Map<String, Object> asObject(Object value, String message) {
        // Si el valor no es un mapa, la estructura JSON no coincide con lo esperado.
        if (!(value instanceof Map<?, ?> mapaCrudo)) {
            throw new IllegalArgumentException(message);
        }

        // Se crea un mapa tipado para no exponer comodines al resto de la clase.
        Map<String, Object> resultado = new java.util.LinkedHashMap<>();

        // Se copian todos los pares asegurando que la clave sea String.
        for (Map.Entry<?, ?> entrada : mapaCrudo.entrySet()) {
            resultado.put(String.valueOf(entrada.getKey()), entrada.getValue());
        }

        // Se devuelve el mapa tipado.
        return resultado;
    }

    // Este metodo valida que el valor sea un arreglo JSON.
    private List<Object> asArray(Object value, String message) {
        // Si el valor no es una lista, la estructura JSON no coincide con lo esperado.
        if (!(value instanceof List<?> lista)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve una copia mutable y tipada a Object.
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

    // Este metodo convierte un numero JSON a double.
    private double asDouble(Object value, String message) {
        // Solo se aceptan instancias de Number.
        if (!(value instanceof Number numero)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve el valor en formato double.
        return numero.doubleValue();
    }

    // Este metodo convierte un valor JSON a boolean.
    private boolean asBoolean(Object value, String message) {
        // Solo se aceptan instancias de Boolean.
        if (!(value instanceof Boolean bool)) {
            throw new IllegalArgumentException(message);
        }

        // Se devuelve el boolean real.
        return bool;
    }
}
