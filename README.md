# Resolución de Laberintos con Grafos (DFS, BFS y Dijkstra)

## Descripción del proyecto
Aplicación en Java que carga un laberinto desde un archivo de texto plano, lo valida y lo representa como un grafo no dirigido con costo unitario (`1`) por movimiento entre posiciones transitables adyacentes (arriba, abajo, izquierda y derecha). Permite resolverlo mediante **DFS**, **BFS** y **Dijkstra**, visualizar la exploración paso a paso, comparar las tres soluciones y medir tiempos de ejecución en nanosegundos (`System.nanoTime()`).

## Nombre
Montesinos Romero Maria Camila

## Fecha de entrega
[DD/MM/2026]

## Requisitos, versión de Java y dependencias
- **Java:** JDK 17 o superior (compatible con Java 8+).
- **Herramienta de compilación / IDE:** IntelliJ IDEA / Maven (`pom.xml`) o compilación directa con `javac` desde terminal.
- **Dependencias externas:** Ninguna (utiliza únicamente la biblioteca estándar de Java).

## Compilación y ejecución

### Opción 1: Desde terminal con `javac` (en paquete `laberinto`)
```bash
mkdir -p out
javac -d out src/main/java/laberinto/*.java
java -cp out laberinto.Main