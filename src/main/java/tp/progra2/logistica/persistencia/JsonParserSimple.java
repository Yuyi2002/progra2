package tp.progra2.logistica.persistencia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Este parser JSON simple permite cargar archivos del TP sin depender de librerias externas.
public class JsonParserSimple {

    // Este metodo recibe el texto JSON completo y devuelve su estructura equivalente en Java.
    public Object parse(String json) {
        // El texto no puede ser nulo.
        if (json == null) {
            throw new IllegalArgumentException("El contenido JSON no puede ser nulo.");
        }

        // Se crea un parser interno con estado de lectura.
        Parser parser = new Parser(json);

        // Se parsea el valor raiz.
        Object valor = parser.parseValue();

        // Se saltean espacios finales por si existen.
        parser.skipWhitespace();

        // Si quedo texto sin consumir, el JSON esta mal formado.
        if (!parser.isAtEnd()) {
            throw new IllegalArgumentException("JSON invalido: sobran caracteres al final.");
        }

        // Se devuelve la estructura parseada.
        return valor;
    }

    // Esta clase interna encapsula la logica de lectura caracter por caracter.
    private static final class Parser {

        // Este campo guarda el texto fuente.
        private final String json;

        // Este indice marca la posicion actual de lectura.
        private int index;

        // Este constructor prepara el parser.
        private Parser(String json) {
            // Se guarda el texto recibido.
            this.json = json;
        }

        // Este metodo parsea cualquier valor JSON valido.
        private Object parseValue() {
            // Se ignoran los espacios previos al valor.
            skipWhitespace();

            // Si ya no hay mas caracteres, el JSON esta incompleto.
            if (isAtEnd()) {
                throw new IllegalArgumentException("JSON invalido: valor inesperadamente vacio.");
            }

            // Se mira el caracter actual para decidir que rutina usar.
            char actual = json.charAt(index);

            // Si empieza con llave, se parsea un objeto.
            if (actual == '{') {
                return parseObject();
            }

            // Si empieza con corchete, se parsea un arreglo.
            if (actual == '[') {
                return parseArray();
            }

            // Si empieza con comillas, se parsea un string.
            if (actual == '"') {
                return parseString();
            }

            // Si empieza con t o f, se parsea un boolean.
            if (actual == 't' || actual == 'f') {
                return parseBoolean();
            }

            // Si empieza con n, se parsea null.
            if (actual == 'n') {
                return parseNull();
            }

            // Si no fue ninguno de los anteriores, debe tratarse de un numero.
            return parseNumber();
        }

        // Este metodo parsea un objeto JSON y lo convierte en un Map.
        private Map<String, Object> parseObject() {
            // Se consume la llave de apertura.
            expect('{');

            // Se crea el mapa que mantendra el orden original.
            Map<String, Object> object = new LinkedHashMap<>();

            // Se ignoran espacios despues de la apertura.
            skipWhitespace();

            // Si lo siguiente es una llave de cierre, el objeto esta vacio.
            if (peek('}')) {
                expect('}');
                return object;
            }

            // Se leen pares clave-valor hasta encontrar el cierre.
            while (true) {
                // La clave de un objeto JSON siempre es un string.
                String key = parseString();

                // Se ignoran espacios antes de los dos puntos.
                skipWhitespace();

                // Se consumen los dos puntos que separan clave y valor.
                expect(':');

                // Se parsea el valor asociado a la clave.
                Object value = parseValue();

                // Se guarda la pareja en el mapa.
                object.put(key, value);

                // Se ignoran espacios antes de la coma o el cierre.
                skipWhitespace();

                // Si aparece coma, sigue otro par clave-valor.
                if (peek(',')) {
                    expect(',');
                    skipWhitespace();
                    continue;
                }

                // Si aparece cierre, el objeto termina correctamente.
                expect('}');
                return object;
            }
        }

        // Este metodo parsea un arreglo JSON y lo convierte en una lista.
        private List<Object> parseArray() {
            // Se consume el corchete de apertura.
            expect('[');

            // Se crea la lista destino.
            List<Object> array = new ArrayList<>();

            // Se ignoran espacios despues de la apertura.
            skipWhitespace();

            // Si lo siguiente es un cierre, el arreglo esta vacio.
            if (peek(']')) {
                expect(']');
                return array;
            }

            // Se leen valores hasta llegar al cierre.
            while (true) {
                // Se parsea el siguiente valor del arreglo.
                array.add(parseValue());

                // Se ignoran espacios antes de la coma o cierre.
                skipWhitespace();

                // Si aparece coma, hay otro elemento por leer.
                if (peek(',')) {
                    expect(',');
                    skipWhitespace();
                    continue;
                }

                // Si no hubo coma, debe cerrarse el arreglo.
                expect(']');
                return array;
            }
        }

        // Este metodo parsea un string manejando escapes comunes.
        private String parseString() {
            // Se consume la comilla inicial.
            expect('"');

            // Este builder acumulara el contenido final.
            StringBuilder builder = new StringBuilder();

            // Se recorren caracteres hasta encontrar la comilla de cierre.
            while (!isAtEnd()) {
                // Se consume el siguiente caracter del texto.
                char actual = json.charAt(index++);

                // Si aparece la comilla de cierre, el string termino.
                if (actual == '"') {
                    return builder.toString();
                }

                // Si aparece una barra inversa, hay una secuencia de escape.
                if (actual == '\\') {
                    // Si la barra inversa esta al final, el JSON esta mal formado.
                    if (isAtEnd()) {
                        throw new IllegalArgumentException("JSON invalido: escape incompleto.");
                    }

                    // Se lee el caracter escapado.
                    char escapado = json.charAt(index++);

                    // Se resuelve cada escape soportado por JSON.
                    switch (escapado) {
                        case '"':
                        case '\\':
                        case '/':
                            builder.append(escapado);
                            break;
                        case 'b':
                            builder.append('\b');
                            break;
                        case 'f':
                            builder.append('\f');
                            break;
                        case 'n':
                            builder.append('\n');
                            break;
                        case 'r':
                            builder.append('\r');
                            break;
                        case 't':
                            builder.append('\t');
                            break;
                        case 'u':
                            builder.append(parseUnicodeEscape());
                            break;
                        default:
                            throw new IllegalArgumentException("JSON invalido: escape no soportado \\" + escapado + ".");
                    }

                    // Una vez resuelto el escape, se sigue con el proximo caracter.
                    continue;
                }

                // Si no hubo escape, el caracter se agrega tal cual.
                builder.append(actual);
            }

            // Si se termina el texto sin cierre de comillas, el string es invalido.
            throw new IllegalArgumentException("JSON invalido: string sin cerrar.");
        }

        // Este metodo parsea un escape unicode del tipo barra-u seguido de cuatro hexadecimales.
        private char parseUnicodeEscape() {
            // Deben quedar al menos cuatro caracteres hexadecimales.
            if (index + 4 > json.length()) {
                throw new IllegalArgumentException("JSON invalido: escape unicode incompleto.");
            }

            // Se extraen exactamente cuatro caracteres hexadecimales.
            String hex = json.substring(index, index + 4);

            // Se avanza el indice para dejar consumida la secuencia.
            index += 4;

            // Se convierte el numero hexadecimal a caracter Java.
            return (char) Integer.parseInt(hex, 16);
        }

        // Este metodo parsea un numero y decide si conviene devolver Long o Double.
        private Number parseNumber() {
            // Se recuerda donde empieza el numero.
            int inicio = index;

            // Si el numero arranca con signo negativo, se consume.
            if (peek('-')) {
                index++;
            }

            // Se consumen los digitos de la parte entera.
            while (!isAtEnd() && Character.isDigit(json.charAt(index))) {
                index++;
            }

            // Esta bandera detecta si el numero requiere parsearse como decimal.
            boolean esDecimal = false;

            // Si aparece punto decimal, se consume junto con sus digitos.
            if (!isAtEnd() && json.charAt(index) == '.') {
                esDecimal = true;
                index++;

                while (!isAtEnd() && Character.isDigit(json.charAt(index))) {
                    index++;
                }
            }

            // Si aparece exponente, el numero tambien debe ser decimal.
            if (!isAtEnd() && (json.charAt(index) == 'e' || json.charAt(index) == 'E')) {
                esDecimal = true;
                index++;

                if (!isAtEnd() && (json.charAt(index) == '+' || json.charAt(index) == '-')) {
                    index++;
                }

                while (!isAtEnd() && Character.isDigit(json.charAt(index))) {
                    index++;
                }
            }

            // Se extrae el texto completo del numero.
            String numero = json.substring(inicio, index);

            // Si hubo punto o exponente, se devuelve Double.
            if (esDecimal) {
                return Double.parseDouble(numero);
            }

            // Si no hubo decimales, se devuelve Long.
            return Long.parseLong(numero);
        }

        // Este metodo parsea los literales true o false.
        private Boolean parseBoolean() {
            // Si arranca con true, se consume y devuelve verdadero.
            if (json.startsWith("true", index)) {
                index += 4;
                return Boolean.TRUE;
            }

            // Si arranca con false, se consume y devuelve falso.
            if (json.startsWith("false", index)) {
                index += 5;
                return Boolean.FALSE;
            }

            // Si no coincide con ninguno, el literal es invalido.
            throw new IllegalArgumentException("JSON invalido: boolean mal formado.");
        }

        // Este metodo parsea el literal null.
        private Object parseNull() {
            // Si arranca con null, se consume y se devuelve null real de Java.
            if (json.startsWith("null", index)) {
                index += 4;
                return null;
            }

            // Si no coincide, el literal es invalido.
            throw new IllegalArgumentException("JSON invalido: null mal formado.");
        }

        // Este metodo consume un caracter esperado o lanza error si no coincide.
        private void expect(char expected) {
            // Si se llego al final o el caracter actual no coincide, el JSON es invalido.
            if (isAtEnd() || json.charAt(index) != expected) {
                throw new IllegalArgumentException("JSON invalido: se esperaba '" + expected + "'.");
            }

            // Si coincide, se avanza una posicion.
            index++;
        }

        // Este metodo dice si el caracter actual coincide con el indicado.
        private boolean peek(char expected) {
            // Solo hay coincidencia si no se llego al final y el caracter actual coincide.
            return !isAtEnd() && json.charAt(index) == expected;
        }

        // Este metodo saltea espacios, tabulaciones y saltos de linea.
        private void skipWhitespace() {
            // Se avanza mientras haya caracteres en blanco.
            while (!isAtEnd() && Character.isWhitespace(json.charAt(index))) {
                index++;
            }
        }

        // Este metodo informa si el indice ya llego al final del texto.
        private boolean isAtEnd() {
            // Se compara el indice actual contra la longitud total del string.
            return index >= json.length();
        }
    }
}
