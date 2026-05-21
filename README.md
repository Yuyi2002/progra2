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

## Guion de exposicion

### 1. Introduccion

Lo primero que conviene decir es:

"Este trabajo practico modela un sistema de gestion logistica. La idea fue resolver cada problema con la estructura de datos mas adecuada segun la consigna. Por eso usamos una pila para camiones, una cola de prioridad para el centro de distribucion, un ABB para depositos y un grafo para rutas."

### 2. Explicar la arquitectura general

Despues conviene mostrar que el proyecto esta dividido en capas:

- `app`: contiene el menu y la entrada principal
- `servicio`: conecta toda la logica del sistema
- `modelo`: representa las entidades del dominio
- `tda`: contiene las estructuras de datos implementadas manualmente
- `persistencia`: carga datos desde JSON
- `test`: valida que todo funcione correctamente

Frase util para decir:

"La clase principal no resuelve toda la logica sola. El proyecto esta dividido para que cada clase tenga una responsabilidad clara."

### 3. Mostrar por donde arranca el programa

Archivo a mostrar:

- `src/main/java/tp/progra2/logistica/app/LogiUadeApp.java`

Que decir:

"El programa arranca en `LogiUadeApp`. Esta clase muestra el menu, lee opciones del usuario y delega el trabajo a `SistemaLogistico`. O sea, la app solo maneja la interaccion por consola, no la logica pesada."

### 4. Mostrar la clase central

Archivo a mostrar:

- `src/main/java/tp/progra2/logistica/servicio/SistemaLogistico.java`

Que decir:

"Esta es la clase mas importante a nivel organizacion. Aca se conectan los paquetes, los camiones, el centro de distribucion, el ABB de depositos y el grafo de rutas. Es como el coordinador general del sistema."

### 5. Explicar Iteracion 1

#### Paquete generico

Archivo a mostrar:

- `src/main/java/tp/progra2/logistica/modelo/Paquete.java`

Que decir:

"Se uso un TDA generico `Paquete<T>` para poder transportar distintos tipos de contenido sin duplicar codigo. Cada paquete tiene ID, peso, destino, urgencia y contenido. Ademas tiene una regla que determina si es prioritario."

#### Tipos de contenido

Archivos a mencionar:

- `modelo/contenido/Electronica.java`
- `modelo/contenido/Alimento.java`
- `modelo/contenido/Fragil.java`

Que decir:

"El generico se aprovecha porque el contenido puede ser electronica, alimento o fragil. Todos implementan la interfaz `ContenidoTransportable`."

#### Camion con pila

Archivos a mostrar:

- `servicio/Camion.java`
- `tda/PilaEnlazada.java`

Que decir:

"Para el camion usamos una pila porque la consigna dice que el ultimo paquete en entrar es el primero en salir. Eso es exactamente una estructura LIFO. Ademas, deshacer la ultima carga queda en `O(1)` porque solo se trabaja con el tope."

#### Centro de distribucion con prioridad

Archivos a mostrar:

- `servicio/CentroDistribucion.java`
- `tda/ColaPrioridadBinaria.java`

Que decir:

"Aca usamos una cola de prioridad porque no todos los paquetes se procesan igual. Si el paquete es urgente o pesa mas de 50 kg, se procesa antes. La estructura elegida fue un heap binario manual."

### 6. Explicar Iteracion 2

#### ABB de depositos

Archivos a mostrar:

- `modelo/Deposito.java`
- `tda/ArbolBinarioDepositos.java`

Que decir:

"Los depositos se guardan en un ABB usando el ID numerico como clave. Esto permite insertar y buscar manteniendo el orden natural. Ademas se agregaron los atributos `visitado` y `fechaUltimaAuditoria` que pedia la consigna."

#### Auditoria en postorden

Que decir:

"La auditoria recorre el ABB en postorden: primero izquierda, despues derecha y al final el nodo actual. Solo se marcan como visitados los depositos que no fueron auditados en los ultimos 30 dias."

#### Reporte por niveles

Que decir:

"Tambien se implemento un metodo para informar que depositos estan en un nivel especifico del arbol, porque eso sirve para coordinar inspecciones regionales."

#### Grafo de rutas

Archivos a mostrar:

- `tda/GrafoDepositos.java`
- `modelo/ResultadoRutaMinima.java`

Que decir:

"La red de rutas se modelo como un grafo con lista de adyacencia. Sobre esa estructura se aplico Dijkstra para encontrar la distancia minima entre dos depositos."

## Orden recomendado para mostrar archivos

Si tenes que hacer una exposicion corta, este es un buen orden:

1. `LogiUadeApp.java`
2. `SistemaLogistico.java`
3. `Paquete.java`
4. `Camion.java`
5. `PilaEnlazada.java`
6. `CentroDistribucion.java`
7. `ColaPrioridadBinaria.java`
8. `Deposito.java`
9. `ArbolBinarioDepositos.java`
10. `GrafoDepositos.java`
11. `InventarioJsonLoader.java` y `RedLogisticaJsonLoader.java`
12. un test de ejemplo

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

## Preguntas que te pueden hacer

### Por que usaste una pila para el camion?

Porque el camion sigue una logica LIFO: el ultimo en entrar es el primero en salir. Ademas, deshacer la ultima carga queda en tiempo constante.

### Por que usaste una cola de prioridad para el centro?

Porque algunos paquetes deben procesarse antes que otros. Una cola comun no serviria si quiero que urgentes y pesados tengan prioridad.

### Por que un ABB para depositos?

Porque la consigna lo pide explicitamente y porque permite organizar los depositos por ID numerico con insercion y busqueda eficientes.

### Que hace el recorrido postorden?

Recorre primero el subarbol izquierdo, despues el derecho y al final procesa el nodo actual.

### Que algoritmo usaste para la ruta minima?

Dijkstra, porque permite encontrar el camino de menor distancia acumulada entre dos nodos del grafo.

### Por que hiciste un parser JSON propio?

Para que el proyecto sea autocontenido y no dependa de librerias externas. Asi se puede compilar y entender todo desde el codigo del TP.

## Como hacer una demo corta

Si queres mostrar el sistema funcionando, conviene hacer esto:

1. cargar el inventario desde JSON
2. cargar la red de depositos desde JSON
3. mostrar un paquete
4. cargarlo en un camion
5. deshacer la ultima carga
6. ingresar paquetes al centro y procesar uno prioritario
7. ejecutar auditoria de depositos
8. consultar depositos por nivel
9. calcular una ruta minima

## Que partes son mas faciles y mas dificiles

Mas faciles de explicar:

- `Paquete`
- `Camion`
- `PilaEnlazada`
- `CentroDistribucion`

Mas tecnicas:

- `JsonParserSimple`
- `ArbolBinarioDepositos`
- `GrafoDepositos`

## Cierre sugerido para la exposicion

Una buena frase de cierre puede ser:

"En conclusion, el trabajo no se resolvio con estructuras elegidas al azar. Cada parte del problema se asocio con una estructura especifica segun su comportamiento: pila para LIFO, cola de prioridad para urgencias, ABB para depositos y grafo para rutas. Eso permite justificar tanto el disenio como la eficiencia."

## Nota sobre el entorno

El proyecto esta preparado para compilar por linea de comandos con `javac` y para correr pruebas con el jar standalone de JUnit si esta disponible en `lib/`.
