package tp.progra2.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tp.progra2.logistica.modelo.Deposito;
import tp.progra2.logistica.tda.ArbolBinarioDepositos;

// Estas pruebas validan la insercion, auditoria y consulta por nivel del ABB.
class ArbolBinarioDepositosTest {

    @Test
    @DisplayName("La auditoria en postorden debe marcar solo depositos pendientes")
    void debeAuditarSoloLosPendientes() {
        // Se crea un ABB vacio.
        ArbolBinarioDepositos arbol = new ArbolBinarioDepositos();

        // Se insertan depositos con distintas fechas de auditoria.
        Deposito raiz = new Deposito(50, "Central", false, null);
        Deposito izquierdo = new Deposito(20, "Cordoba", false, LocalDateTime.parse("2026-01-15T10:00:00"));
        Deposito derecho = new Deposito(80, "Rosario", false, LocalDateTime.parse("2026-04-10T10:00:00"));

        arbol.insertar(raiz);
        arbol.insertar(izquierdo);
        arbol.insertar(derecho);

        // Se ejecuta la auditoria con fecha de referencia fija.
        List<Deposito> auditados = arbol.auditarDepositosPendientes(LocalDateTime.parse("2026-04-16T12:00:00"));

        // El deposito sin auditoria previa debe quedar marcado.
        assertTrue(raiz.isVisitado());

        // El deposito con auditoria vieja tambien debe quedar marcado.
        assertTrue(izquierdo.isVisitado());

        // El deposito auditado recientemente no debe marcarse en esta corrida.
        assertFalse(derecho.isVisitado());

        // Solo dos depositos debieron auditarse efectivamente.
        assertEquals(2, auditados.size());
    }

    @Test
    @DisplayName("La auditoria debe devolver los depositos pendientes en postorden")
    void debeAuditarEnPostorden() {
        // Se crea un ABB donde todos los depositos requieren auditoria.
        ArbolBinarioDepositos arbol = new ArbolBinarioDepositos();

        arbol.insertar(new Deposito(50, "Central", false, null));
        arbol.insertar(new Deposito(20, "Cordoba", false, null));
        arbol.insertar(new Deposito(80, "Rosario", false, null));
        arbol.insertar(new Deposito(10, "Mendoza", false, null));
        arbol.insertar(new Deposito(30, "Tucuman", false, null));

        // Se ejecuta la auditoria con fecha fija.
        List<Deposito> auditados = arbol.auditarDepositosPendientes(LocalDateTime.parse("2026-04-16T12:00:00"));

        // El orden esperado es izquierda, derecha y nodo actual.
        assertEquals(5, auditados.size());
        assertEquals(10, auditados.get(0).getId());
        assertEquals(30, auditados.get(1).getId());
        assertEquals(20, auditados.get(2).getId());
        assertEquals(80, auditados.get(3).getId());
        assertEquals(50, auditados.get(4).getId());
    }

    @Test
    @DisplayName("El reporte por niveles debe devolver solo los nodos del nivel pedido")
    void debeListarDepositosPorNivel() {
        // Se crea un ABB vacio.
        ArbolBinarioDepositos arbol = new ArbolBinarioDepositos();

        // Se arma una estructura simple para validar niveles.
        arbol.insertar(new Deposito(50, "Central", false, null));
        arbol.insertar(new Deposito(20, "Cordoba", false, null));
        arbol.insertar(new Deposito(80, "Rosario", false, null));
        arbol.insertar(new Deposito(10, "Mendoza", false, null));
        arbol.insertar(new Deposito(30, "Tucuman", false, null));

        // Se consulta el nivel 1, que deberia contener los hijos de la raiz.
        List<Deposito> nivelUno = arbol.obtenerDepositosEnNivel(1);

        // El nivel 1 debe tener exactamente dos depositos.
        assertEquals(2, nivelUno.size());

        // Los IDs esperados son 20 y 80.
        assertEquals(20, nivelUno.get(0).getId());
        assertEquals(80, nivelUno.get(1).getId());
    }
}
