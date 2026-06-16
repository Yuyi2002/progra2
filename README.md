# TP Progra 2 - LogiUADE 2026

- Iteracion 1: `Paquete<T>`, camiones con pila, centro de distribucion con prioridad y carga inicial desde JSON.
- Iteracion 2: ABB manual para depositos, auditoria en postorden, reporte por niveles y grafo con ruta minima.
- Pruebas unitarias con JUnit para los casos principales.

## Objetivo del sistema

El sistema simula una empresa de logistica que necesita:

- registrar paquetes de distintos tipos
- cargarlos en camiones
- procesarlos segun prioridad en el centro de distribucion
- administrar depositos con un ABB
- calcular rutas minimas entre depositos usando un grafo

## Estructura del proyecto

- `src/main/java`: codigo fuente principal
- `src/test/java`: pruebas unitarias
- `data`: archivos JSON de ejemplo
- `scripts`: scripts PowerShell para compilar, ejecutar y probar

## Complejidades importantes

| Operacion principal | Tiempo | Espacio auxiliar | Motivo |
| --- | --- | --- | --- |
| Registrar paquete en inventario | `O(1)` promedio | `O(1)` | Usa `LinkedHashMap` por ID. |
| Buscar paquete por ID | `O(1)` promedio | `O(1)` | Consulta directa en `LinkedHashMap`. |
| Cargar paquete en camion | `O(1)` | `O(1)` | Apila en el tope de `PilaEnlazada`. |
| Deshacer ultima carga de camion | `O(1)` | `O(1)` | Desapila el tope. |
| Descargar siguiente paquete de camion | `O(1)` | `O(1)` | Sigue la politica LIFO. |
| Encolar en centro de distribucion | `O(log n)` | `O(1)` | Inserta y reacomoda el heap binario. |
| Procesar siguiente paquete prioritario | `O(log n)` | `O(1)` | Quita la raiz y restaura el heap. |
| Listar pendientes demorados | `O(n log n)` | `O(n)` | Filtra pendientes y ordena el resultado. |
| Insertar deposito en ABB | `O(log n)` promedio, `O(n)` peor caso | `O(h)` | Recorre la altura `h` del arbol por recursion. |
| Buscar deposito en ABB | `O(log n)` promedio, `O(n)` peor caso | `O(h)` | Baja por una rama segun el ID. |
| Auditoria postorden | `O(n)` | `O(h)` | Visita todos los nodos y usa pila recursiva. |
| Reporte por niveles | `O(n)` | `O(h)` | Recorre el arbol hasta el nivel pedido. |
| Ruta minima con Dijkstra | `O((V + E) log V)` | `O(V + E)` | Usa lista de adyacencia, mapas y heap. |


## Nota sobre el entorno

El proyecto esta preparado para compilar por linea de comandos con `javac` y para correr pruebas con el jar standalone de JUnit si esta disponible en `lib/`.
