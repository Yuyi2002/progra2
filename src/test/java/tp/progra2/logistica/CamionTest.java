package tp.progra2.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.modelo.contenido.Electronica;
import tp.progra2.logistica.servicio.Camion;

// Estas pruebas verifican el comportamiento LIFO del camion.
class CamionTest {

    @Test
    @DisplayName("El camion debe respetar el orden LIFO y permitir deshacer la ultima carga")
    void debeRespetarLifoYDeshacer() {
        // Se crea un camion vacio para el escenario de prueba.
        Camion camion = new Camion("CAM-TEST");

        // Se crean tres paquetes con distinto ID para reconocer el orden.
        Paquete<Electronica> primero = new Paquete<>("P1", 10.0, "Cordoba", false, new Electronica("Mouse", 10.0));
        Paquete<Electronica> segundo = new Paquete<>("P2", 11.0, "Rosario", false, new Electronica("Teclado", 15.0));
        Paquete<Electronica> tercero = new Paquete<>("P3", 12.0, "Salta", false, new Electronica("Monitor", 100.0));

        // Se cargan los tres paquetes en ese orden.
        camion.cargarPaquete(primero);
        camion.cargarPaquete(segundo);
        camion.cargarPaquete(tercero);

        // El tope debe ser el ultimo elemento cargado.
        assertSame(tercero, camion.verProximoADescargar());

        // Deshacer debe quitar tambien al ultimo paquete cargado.
        assertSame(tercero, camion.deshacerUltimaCarga());

        // Luego de deshacer, el siguiente a descargar debe ser el segundo.
        assertSame(segundo, camion.descargarSiguientePaquete());

        // Finalmente debe quedar solo el primer paquete.
        assertSame(primero, camion.descargarSiguientePaquete());

        // Despues de vaciarlo, el camion debe quedar sin carga.
        assertTrue(camion.estaVacio());
        assertEquals(0, camion.cantidadPaquetes());
    }
}
