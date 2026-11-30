package laberinto;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Laberinto {
    private final char[][] grid;
    private final Grafo grafo;

    private Laberinto(char[][] grid, Grafo grafo) {
        this.grid = grid;
        this.grafo = grafo;
    }

    public Grafo getGrafo() {
        return grafo;
    }

    public static Laberinto cargarDesdeArchivo(String rutaStr) throws IOException, IllegalArgumentException {
        Path ruta = Paths.get(rutaStr);
        if (!Files.exists(ruta)) {
            throw new IllegalArgumentException("El archivo no existe: " + rutaStr);
        }
        if (!Files.isRegularFile(ruta) || !Files.isReadable(ruta)) {
            throw new IllegalArgumentException("El archivo no se puede leer: " + rutaStr);
        }

        byte[] bytes = Files.readAllBytes(ruta);
        if (bytes.length == 0) {
            throw new IllegalArgumentException("El archivo esta vacio.");
        }

        String contenido = new String(bytes, StandardCharsets.UTF_8);
        // Normaliza \r\n y \r a \n sin aplicar trim() a las lineas
        contenido = contenido.replace("\r\n", "\n").replace("\r", "\n");
        String[] lineas = contenido.split("\n", -1);

        int numLineas = lineas.length;
        if (numLineas == 0 || (numLineas == 1 && lineas[0].isEmpty())) {
            throw new IllegalArgumentException("El archivo no contiene renglones validos.");
        }

        int anchoEsperado = lineas[0].length();
        if (anchoEsperado == 0) {
            throw new IllegalArgumentException("Los renglones no pueden tener longitud cero.");
        }

        char[][] grid = new char[numLineas][anchoEsperado];
        List<int[]> explicitE = new ArrayList<>();
        List<int[]> explicitS = new ArrayList<>();

        for (int f = 0; f < numLineas; f++) {
            String linea = lineas[f];
            if (linea.length() != anchoEsperado) {
                throw new IllegalArgumentException(
                        "Longitud inconsistente en el renglon " + (f + 1) +
                                " (esperado " + anchoEsperado + ", encontrado " + linea.length() + ")."
                );
            }
            for (int c = 0; c < anchoEsperado; c++) {
                char ch = linea.charAt(c);
                if (ch == '\t') {
                    throw new IllegalArgumentException(
                            "No se permiten tabulaciones en (" + (f + 1) + "," + (c + 1) + ")."
                    );
                }
                if (!esCaracterValido(ch)) {
                    throw new IllegalArgumentException(
                            "Caracter invalido '" + ch + "' en (" + (f + 1) + "," + (c + 1) + ")."
                    );
                }
                grid[f][c] = ch;
                if (ch == 'E') {
                    explicitE.add(new int[]{f, c});
                } else if (ch == 'S') {
                    explicitS.add(new int[]{f, c});
                }
            }
        }

        int entradaId;
        int salidaId;

        if (!explicitE.isEmpty() || !explicitS.isEmpty()) {
            if (explicitE.size() != 1 || explicitS.size() != 1) {
                throw new IllegalArgumentException(
                        "Si se usan E o S, debe haber exactamente una E y una S."
                );
            }
            entradaId = -2;
            salidaId = -3;
        } else {
            List<int[]> perimetro = obtenerTransitablesPerimetro(grid);
            if (perimetro.size() != 2) {
                throw new IllegalArgumentException(
                        "Sin marcas explicitas, debe haber exactamente 2 posiciones transitables en el perimetro (encontradas: " +
                                perimetro.size() + ")."
                );
            }
            entradaId = -2;
            salidaId = -3;
        }

        Vertices vertices = new Vertices();
        int[][] idPorCelda = new int[numLineas][anchoEsperado];

        for (int f = 0; f < numLineas; f++) {
            for (int c = 0; c < anchoEsperado; c++) {
                idPorCelda[f][c] = -1;
            }
        }

        int nextId = 0;
        int idE = -1;
        int idS = -1;

        for (int f = 0; f < numLineas; f++) {
            for (int c = 0; c < anchoEsperado; c++) {
                if (esTransitable(grid[f][c])) {
                    Vertice v = new Vertice(nextId, f, c);
                    vertices.agregar(v);
                    idPorCelda[f][c] = nextId;
                    if (grid[f][c] == 'E') {
                        idE = nextId;
                    } else if (grid[f][c] == 'S') {
                        idS = nextId;
                    }
                    nextId++;
                }
            }
        }

        if (!explicitE.isEmpty() || !explicitS.isEmpty()) {
            entradaId = idE;
            salidaId = idS;
        } else {
            List<int[]> perimetro = obtenerTransitablesPerimetro(grid);
            int[] p1 = perimetro.get(0);
            int[] p2 = perimetro.get(1);
            entradaId = idPorCelda[p1[0]][p1[1]];
            salidaId = idPorCelda[p2[0]][p2[1]];
        }

        Grafo grafo = new Grafo(vertices, entradaId, salidaId, idPorCelda);

        // Conectar vecinos horizontales y verticales entre posiciones transitables
        for (int f = 0; f < numLineas; f++) {
            for (int c = 0; c < anchoEsperado; c++) {
                int u = idPorCelda[f][c];
                if (u != -1) {
                    if (c + 1 < anchoEsperado && idPorCelda[f][c + 1] != -1) {
                        grafo.agregarArco(new Arcos(u, idPorCelda[f][c + 1], 1));
                    }
                    if (f + 1 < numLineas && idPorCelda[f + 1][c] != -1) {
                        grafo.agregarArco(new Arcos(u, idPorCelda[f + 1][c], 1));
                    }
                }
            }
        }

        return new Laberinto(grid, grafo);
    }

    private static boolean esCaracterValido(char ch) {
        return ch == '+' || ch == '-' || ch == '|' || ch == ' ' || ch == '#' || ch == 'E' || ch == 'S';
    }

    private static boolean esTransitable(char ch) {
        return ch == ' ' || ch == '#' || ch == 'E' || ch == 'S';
    }

    // Recorre arriba -> abajo y de izquierda a derecha, contando cada esquina una sola vez
    private static List<int[]> obtenerTransitablesPerimetro(char[][] grid) {
        int filas = grid.length;
        int cols = grid[0].length;
        List<int[]> resultado = new ArrayList<>();
        Set<Long> visitadas = new HashSet<>();

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                boolean enBorde = (f == 0 || f == filas - 1 || c == 0 || c == cols - 1);
                if (enBorde && esTransitable(grid[f][c])) {
                    long clave = (((long) f) << 32) | (c & 0xffffffffL);
                    if (visitadas.add(clave)) {
                        resultado.add(new int[]{f, c});
                    }
                }
            }
        }
        return resultado;
    }

    public void despliegaLaberinto(List<Vertice> ordenVisita, boolean pasoAPaso, long pausaMs, java.util.Scanner sc) {
        Vertice entrada = grafo.getVertice(grafo.getEntradaId());
        Vertice salida = grafo.getVertice(grafo.getSalidaId());
        List<Vertice> caminoFinal = grafo.getUltimoCamino();
        boolean haySolucion = grafo.isUltimaSolucionEncontrada();

        Set<Integer> enCamino = new HashSet<>();
        if (haySolucion) {
            for (Vertice v : caminoFinal) {
                enCamino.add(v.getId());
            }
        }

        Set<Integer> visitadosAcumulados = new HashSet<>();

        System.out.println("\nLeyenda: '+' '-' '|' = pared | 'E' = entrada | 'S' = salida | '@' = actual | '.' = visitado | '*' = camino final | ' ' = libre");

        for (int paso = 0; paso < ordenVisita.size(); paso++) {
            Vertice actual = ordenVisita.get(paso);
            visitadosAcumulados.add(actual.getId());

            System.out.println("\n--- Paso " + (paso + 1) + " de " + ordenVisita.size() + " | Actual: " + actual + " ---");
            imprimirEstado(entrada, salida, actual, visitadosAcumulados, Collections.emptySet());

            if (pasoAPaso) {
                if (pausaMs > 0) {
                    try {
                        Thread.sleep(pausaMs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    System.out.print("Presiona ENTER para avanzar...");
                    sc.nextLine();
                }
            }
        }

        System.out.println("\n=== Resultado final de la exploracion ===");
        imprimirEstado(entrada, salida, null, visitadosAcumulados, enCamino);

        if (haySolucion) {
            System.out.println("Solucion encontrada. Longitud en movimientos: " + (caminoFinal.size() - 1));
            System.out.print("Camino: ");
            for (int i = 0; i < caminoFinal.size(); i++) {
                System.out.print(caminoFinal.get(i));
                if (i < caminoFinal.size() - 1) {
                    System.out.print(" -> ");
                }
            }
            System.out.println();
        } else {
            System.out.println("No existe camino desde la entrada hasta la salida.");
        }
    }

    public void imprimirSolucionEstatica(String nombreAlg, List<Vertice> ordenVisita,
                                         List<Vertice> camino, boolean haySolucion, long tiempoNs) {
        Vertice entrada = grafo.getVertice(grafo.getEntradaId());
        Vertice salida = grafo.getVertice(grafo.getSalidaId());

        Set<Integer> visitadosIds = new HashSet<>();
        for (Vertice v : ordenVisita) {
            visitadosIds.add(v.getId());
        }

        Set<Integer> caminoIds = new HashSet<>();
        if (haySolucion) {
            for (Vertice v : camino) {
                caminoIds.add(v.getId());
            }
        }

        System.out.println("\n==========================================");
        System.out.println("Algoritmo: " + nombreAlg);
        System.out.println("Tiempo de ejecucion: " + tiempoNs + " ns");
        System.out.println("Vertices visitados: " + ordenVisita.size());

        imprimirEstado(entrada, salida, null, visitadosIds, caminoIds);

        if (haySolucion) {
            System.out.println("Longitud del camino en movimientos: " + (camino.size() - 1));
        } else {
            System.out.println("No existe camino entre la entrada y la salida.");
        }
    }

    private void imprimirEstado(Vertice entrada, Vertice salida, Vertice actual,
                                Set<Integer> visitadosIds, Set<Integer> caminoIds) {

        int[][] idPorCelda = new int[grid.length][grid[0].length];

        for (int f = 0; f < grid.length; f++) {
            for (int c = 0; c < grid[0].length; c++) {
                idPorCelda[f][c] = -1;
            }
        }


        int idCounter = 0;
        for (int f = 0; f < grid.length; f++) {
            for (int c = 0; c < grid[0].length; c++) {
                if (esTransitable(grid[f][c])) {
                    idPorCelda[f][c] = idCounter++;
                }
            }
        }

        for (int f = 0; f < grid.length; f++) {
            StringBuilder sb = new StringBuilder(grid[0].length);
            for (int c = 0; c < grid[0].length; c++) {
                char original = grid[f][c];
                if (!esTransitable(original)) {
                    sb.append(original);
                    continue;
                }
                int id = idPorCelda[f][c];
                if (actual != null && actual.getId() == id) {
                    sb.append('@');
                } else if (entrada != null && entrada.getId() == id) {
                    sb.append('E');
                } else if (salida != null && salida.getId() == id) {
                    sb.append('S');
                } else if (caminoIds.contains(id)) {
                    sb.append('*');
                } else if (visitadosIds.contains(id)) {
                    sb.append('.');
                } else {
                    sb.append(' ');
                }
            }
            System.out.println(sb.toString());
        }
    }
}