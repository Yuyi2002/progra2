# TP Progra 2 - LogiUADE 2026

Proyecto resuelto en Java siguiendo la consigna del TPO:

- Iteracion 1: `Paquete<T>`, camiones con pila, centro de distribucion con prioridad y carga inicial desde JSON.
- Iteracion 2: ABB manual para depositos, auditoria en postorden, reporte por niveles y grafo con ruta minima.
- Pruebas unitarias con JUnit para los casos principales.

## Estructura

- `src/main/java`: codigo fuente principal.
- `src/test/java`: pruebas unitarias.
- `data`: archivos JSON de ejemplo.
- `scripts`: scripts PowerShell para compilar, ejecutar y probar.

## Ideas clave para defender el TP

- Se usa una `PilaEnlazada` en los camiones porque la carga/descarga sigue la regla LIFO.
- La operacion "deshacer ultima carga" queda en `O(1)` porque solo toca el nodo del tope.
- El centro de distribucion usa una `ColaPrioridadBinaria` para procesar primero los paquetes urgentes o pesados.
- La red de depositos se resuelve con un `ArbolBinarioDepositos` implementado manualmente, tal como pide la consigna.
- La ruta minima entre depositos se calcula con Dijkstra sobre un grafo con lista de adyacencia.
- La carga inicial desde JSON se hace sin librerias externas, usando un parser simple para que el proyecto sea autocontenido.

## Complejidades importantes

- Carga en camion: `O(1)`.
- Deshacer carga en camion: `O(1)`.
- Encolar en centro de distribucion: `O(log n)`.
- Procesar siguiente paquete prioritario: `O(log n)`.
- Buscar deposito en ABB balanceado: `O(log n)` promedio.
- Insertar deposito en ABB balanceado: `O(log n)` promedio.
- Reporte por niveles: `O(n)`.
- Ruta minima con Dijkstra: `O((V + E) log V)` usando heap.

## Nota sobre el entorno

El proyecto esta preparado para compilar por linea de comandos con `javac` y para correr pruebas con el jar standalone de JUnit si esta disponible en `lib/`.
