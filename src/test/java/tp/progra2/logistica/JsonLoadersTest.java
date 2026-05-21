package tp.progra2.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tp.progra2.logistica.persistencia.DatosInventario;
import tp.progra2.logistica.persistencia.DatosRedLogistica;
import tp.progra2.logistica.persistencia.InventarioJsonLoader;
import tp.progra2.logistica.persistencia.RedLogisticaJsonLoader;

// Estas pruebas validan que los JSON de ejemplo puedan cargarse correctamente.
class JsonLoadersTest {

    @Test
    @DisplayName("El loader de inventario debe leer camiones y paquetes desde JSON")
    void debeCargarInventario() throws IOException {
        // Se crea el loader del inventario.
        InventarioJsonLoader loader = new InventarioJsonLoader();

        // Se lee el archivo de ejemplo incluido en el proyecto.
        DatosInventario datos = loader.cargar(Path.of("data", "inventario.json"));

        // Deben recuperarse los tres camiones declarados.
        assertEquals(3, datos.getCamiones().size());

        // Deben recuperarse los cinco paquetes declarados.
        assertEquals(5, datos.getPaquetes().size());

        // El primer paquete del ejemplo no esta marcado como urgente.
        assertFalse(datos.getPaquetes().get(0).isUrgente());

        // El campo minutosIngreso debe haberse cargado desde el JSON.
        assertEquals(5, datos.getPaquetes().get(0).getMinutosIngreso());
    }

    @Test
    @DisplayName("El loader de red debe leer depositos y rutas desde JSON")
    void debeCargarRedLogistica() throws IOException {
        // Se crea el loader de red logistica.
        RedLogisticaJsonLoader loader = new RedLogisticaJsonLoader();

        // Se lee el archivo de ejemplo incluido en el proyecto.
        DatosRedLogistica datos = loader.cargar(Path.of("data", "red-logistica.json"));

        // Deben recuperarse todos los depositos declarados.
        assertEquals(6, datos.getDepositos().size());

        // Deben recuperarse todas las rutas declaradas.
        assertEquals(7, datos.getRutas().size());
    }

    @Test
    @DisplayName("El loader de red debe aceptar la estructura sugerida por el enunciado")
    void debeCargarRedLogisticaConFormatoDelEnunciado() throws IOException {
        // Se crea un archivo temporal con los alias del PDF: depositos con tilde, auditado y conexiones.
        Path archivoTemporal = Files.createTempFile("red-logistica-consigna", ".json");

        try {
            Files.writeString(archivoTemporal, """
                    {
                      "dep\\u00f3sitos": [
                        {
                          "id": 50,
                          "nombre": "Hub Central Buenos Aires",
                          "auditado": true,
                          "conexiones": [20]
                        },
                        {
                          "id": 20,
                          "nombre": "Deposito Cordoba",
                          "auditado": false,
                          "conexiones": [50]
                        }
                      ]
                    }
                    """);

            RedLogisticaJsonLoader loader = new RedLogisticaJsonLoader();
            DatosRedLogistica datos = loader.cargar(archivoTemporal);

            assertEquals(2, datos.getDepositos().size());
            assertTrue(datos.getDepositos().get(0).isVisitado());
            assertEquals(1, datos.getRutas().size());
            assertEquals(50, datos.getRutas().get(0).getOrigen());
            assertEquals(20, datos.getRutas().get(0).getDestino());
            assertEquals(1.0, datos.getRutas().get(0).getDistanciaKm());
        } finally {
            Files.deleteIfExists(archivoTemporal);
        }
    }
}
