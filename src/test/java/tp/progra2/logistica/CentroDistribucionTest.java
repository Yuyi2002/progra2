package tp.progra2.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tp.progra2.logistica.modelo.Paquete;
import tp.progra2.logistica.modelo.contenido.Electronica;
import tp.progra2.logistica.servicio.CentroDistribucion;

// Estas pruebas verifican la regla de prioridad del centro de distribucion.
class CentroDistribucionTest {

    @Test
    @DisplayName("Los paquetes urgentes o pesados deben salir antes que los estandar")
    void debePriorizarUrgentesYPesados() {
        // Se crea el centro de distribucion vacio.
        CentroDistribucion centro = new CentroDistribucion();

        // Se crean paquetes con distintas prioridades.
        Paquete<Electronica> estandar = new Paquete<>("P1", 10.0, "Cordoba", false, new Electronica("Mouse", 10.0));
        Paquete<Electronica> urgente = new Paquete<>("P2", 8.0, "Rosario", true, new Electronica("Router", 20.0));
        Paquete<Electronica> pesado = new Paquete<>("P3", 70.0, "Mendoza", false, new Electronica("Servidor", 5000.0));
        Paquete<Electronica> estandarDos = new Paquete<>("P4", 15.0, "Salta", false, new Electronica("Webcam", 30.0));

        // Se cargan en un orden mezclado.
        centro.recibirPaquete(estandar);
        centro.recibirPaquete(urgente);
        centro.recibirPaquete(pesado);
        centro.recibirPaquete(estandarDos);

        // Primero debe salir el urgente porque entro antes que el pesado y ambos son prioritarios.
        assertSame(urgente, centro.procesarSiguientePaquete());

        // Luego debe salir el pesado.
        assertSame(pesado, centro.procesarSiguientePaquete());

        // Entre los estandar se respeta el orden de llegada.
        assertSame(estandar, centro.procesarSiguientePaquete());
        assertSame(estandarDos, centro.procesarSiguientePaquete());

        // Al final ya no deben quedar pendientes.
        assertEquals(0, centro.cantidadPendientes());
    }

    @Test
    @DisplayName("Debe listar los paquetes pendientes demorados en el centro")
    void debeListarPaquetesPendientesDemorados() {
        CentroDistribucion centro = new CentroDistribucion();

        Paquete<Electronica> paqueteRapido = new Paquete<>("P1", 10.0, "Cordoba", false, 10, new Electronica("Mouse", 10.0));
        Paquete<Electronica> paqueteRetrasado = new Paquete<>("P2", 8.0, "Rosario", false, 45, new Electronica("Router", 20.0));
        Paquete<Electronica> paqueteMuyRetrasado = new Paquete<>("P3", 5.0, "Mendoza", false, 90, new Electronica("Monitor", 100.0));

        centro.recibirPaquete(paqueteRapido);
        centro.recibirPaquete(paqueteRetrasado);
        centro.recibirPaquete(paqueteMuyRetrasado);

        assertEquals(2, centro.listarPaquetesPendientesDemorados().size());
        assertEquals(paqueteMuyRetrasado, centro.listarPaquetesPendientesDemorados().get(0));
        assertEquals(paqueteRetrasado, centro.listarPaquetesPendientesDemorados().get(1));
    }
}
