package tp.progra2.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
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
}
