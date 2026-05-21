package tp.progra2.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tp.progra2.logistica.modelo.ResultadoRutaMinima;
import tp.progra2.logistica.tda.GrafoDepositos;

// Estas pruebas validan el calculo de ruta minima del grafo.
class GrafoDepositosTest {

    @Test
    @DisplayName("Dijkstra debe encontrar el camino mas corto por kilometros")
    void debeEncontrarLaRutaMinima() {
        // Se crea un grafo vacio.
        GrafoDepositos grafo = new GrafoDepositos();

        // Se agregan los depositos que participaran del ejemplo.
        grafo.agregarDeposito(50);
        grafo.agregarDeposito(20);
        grafo.agregarDeposito(80);
        grafo.agregarDeposito(30);

        // Se conectan con distancias donde existe un camino claramente mejor.
        grafo.conectarBidireccional(50, 20, 10.0);
        grafo.conectarBidireccional(20, 30, 5.0);
        grafo.conectarBidireccional(50, 80, 2.0);
        grafo.conectarBidireccional(80, 30, 2.0);

        // Se calcula la ruta minima desde 50 hasta 30.
        ResultadoRutaMinima resultado = grafo.calcularRutaMinima(50, 30);

        // Debe haberse encontrado una ruta valida.
        assertTrue(resultado.isEncontrada());

        // La mejor ruta es 50 -> 80 -> 30 con distancia 4.
        assertEquals(4.0, resultado.getDistanciaTotal());
        assertEquals(3, resultado.getCamino().size());
        assertEquals(50, resultado.getCamino().get(0));
        assertEquals(80, resultado.getCamino().get(1));
        assertEquals(30, resultado.getCamino().get(2));
    }

    @Test
    @DisplayName("Dijkstra debe informar cuando no existe camino entre depositos")
    void debeInformarRutaInexistente() {
        // Se crea un grafo con dos componentes desconectados.
        GrafoDepositos grafo = new GrafoDepositos();

        grafo.agregarDeposito(10);
        grafo.agregarDeposito(20);
        grafo.agregarDeposito(30);
        grafo.conectarBidireccional(10, 20, 5.0);

        // Se intenta llegar a un deposito que no tiene conexion con el origen.
        ResultadoRutaMinima resultado = grafo.calcularRutaMinima(10, 30);

        assertFalse(resultado.isEncontrada());
        assertTrue(resultado.getCamino().isEmpty());
    }
}
