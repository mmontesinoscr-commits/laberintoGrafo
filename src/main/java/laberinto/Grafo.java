package laberinto;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class Grafo {
    public static class ResultadoAlgoritmo {
        public final String nombre;
        public final List<Vertice> ordenVisita;
        public final List<Vertice> camino;
        public final boolean haySolucion;
        public final long tiempoNs;

        public ResultadoAlgoritmo(String nombre, List<Vertice> ordenVisita,
                                  List<Vertice> camino, boolean haySolucion, long tiempoNs) {
            this.nombre = nombre;
            this.ordenVisita = ordenVisita;
            this.camino = camino;
            this.haySolucion = haySolucion;
            this.tiempoNs = tiempoNs;
        }

        public int longitudMovimientos() {
            return haySolucion && camino.size() > 0 ? camino.size() - 1 : -1;
        }
    }

    private final Vertices vertices;
    private final int[][] matrizAdyacencia; // 0 = sin conexion, >0 = costo
    private final int entradaId;
    private final int salidaId;
    private final int[][] idPorCelda;

    private List<Vertice> ultimoCamino;
    private boolean ultimaSolucionEncontrada;
    private long ultimoTiempoNs;

    public Grafo(Vertices vertices, int entradaId, int salidaId, int[][] idPorCelda) {
        this.vertices = vertices;
        this.entradaId = entradaId;
        this.salidaId = salidaId;
        this.idPorCelda = idPorCelda;
        int n = vertices.tamano();
        this.matrizAdyacencia = new int[n][n];
        this.ultimoCamino = new ArrayList<>();
        this.ultimaSolucionEncontrada = false;
        this.ultimoTiempoNs = 0L;
    }

    public void agregarArco(Arcos arco) {
        int u = arco.getOrigenId();
        int v = arco.getDestinoId();
        int costo = arco.getCosto();
        if (u >= 0 && v >= 0 && u < matrizAdyacencia.length && v < matrizAdyacencia.length) {
            matrizAdyacencia[u][v] = costo;
            matrizAdyacencia[v][u] = costo;
        }
    }

    public int getEntradaId() {
        return entradaId;
    }

    public int getSalidaId() {
        return salidaId;
    }

    public Vertice getVertice(int id) {
        return vertices.obtener(id);
    }

    public List<Vertice> getUltimoCamino() {
        return ultimoCamino;
    }

    public boolean isUltimaSolucionEncontrada() {
        return ultimaSolucionEncontrada;
    }

    public long getUltimoTiempoNs() {
        return ultimoTiempoNs;
    }

    private List<Vertice> vecinosEnOrden(Vertice actual) {
        int[][] dirs = {
                {-1, 0}, // arriba
                {0, 1},  // derecha
                {1, 0},  // abajo
                {0, -1}  // izquierda
        };
        List<Vertice> lista = new ArrayList<>();
        int filas = idPorCelda.length;
        int cols = idPorCelda[0].length;

        for (int[] d : dirs) {
            int nf = actual.getFila() + d[0];
            int nc = actual.getColumna() + d[1];
            if (nf >= 0 && nf < filas && nc >= 0 && nc < cols) {
                int vecId = idPorCelda[nf][nc];
                if (vecId != -1 && matrizAdyacencia[actual.getId()][vecId] > 0) {
                    lista.add(vertices.obtener(vecId));
                }
            }
        }
        return lista;
    }

    private List<Vertice> reconstruirCamino(Map<Integer, Integer> predecesor) {
        if (!predecesor.containsKey(salidaId) && entradaId != salidaId) {
            return new ArrayList<>();
        }
        LinkedList<Vertice> camino = new LinkedList<>();
        Integer curr = salidaId;
        while (curr != null) {
            camino.addFirst(vertices.obtener(curr));
            if (curr == entradaId) {
                break;
            }
            curr = predecesor.get(curr);
        }
        if (camino.isEmpty() || camino.getFirst().getId() != entradaId) {
            return new ArrayList<>();
        }
        return camino;
    }

    public List<Vertice> DFS() {
        long inicio = System.nanoTime();
        List<Vertice> visitados = new ArrayList<>();
        Set<Integer> descubiertos = new HashSet<>();
        Map<Integer, Integer> predecesor = new HashMap<>();
        Deque<Vertice> pila = new ArrayDeque<>();

        Vertice origen = vertices.obtener(entradaId);
        pila.push(origen);
        descubiertos.add(entradaId);

        while (!pila.isEmpty()) {
            Vertice actual = pila.pop();
            visitados.add(actual);

            if (actual.getId() == salidaId) {
                break;
            }

            List<Vertice> vecinos = vecinosEnOrden(actual);
            for (int i = vecinos.size() - 1; i >= 0; i--) {
                Vertice vec = vecinos.get(i);
                if (!descubiertos.contains(vec.getId())) {
                    descubiertos.add(vec.getId());
                    predecesor.put(vec.getId(), actual.getId());
                    pila.push(vec);
                }
            }
        }

        List<Vertice> camino = reconstruirCamino(predecesor);
        boolean resuelto = !camino.isEmpty();
        long fin = System.nanoTime();

        this.ultimoCamino = camino;
        this.ultimaSolucionEncontrada = resuelto;
        this.ultimoTiempoNs = fin - inicio;
        return visitados;
    }

    public List<Vertice> BFS() {
        long inicio = System.nanoTime();
        List<Vertice> visitados = new ArrayList<>();
        Set<Integer> descubiertos = new HashSet<>();
        Map<Integer, Integer> predecesor = new HashMap<>();
        Queue<Vertice> cola = new ArrayDeque<>();

        Vertice origen = vertices.obtener(entradaId);
        cola.offer(origen);
        descubiertos.add(entradaId);

        while (!cola.isEmpty()) {
            Vertice actual = cola.poll();
            visitados.add(actual);

            if (actual.getId() == salidaId) {
                break;
            }

            for (Vertice vec : vecinosEnOrden(actual)) {
                if (!descubiertos.contains(vec.getId())) {
                    descubiertos.add(vec.getId());
                    predecesor.put(vec.getId(), actual.getId());
                    cola.offer(vec);
                }
            }
        }

        List<Vertice> camino = reconstruirCamino(predecesor);
        boolean resuelto = !camino.isEmpty();
        long fin = System.nanoTime();

        this.ultimoCamino = camino;
        this.ultimaSolucionEncontrada = resuelto;
        this.ultimoTiempoNs = fin - inicio;
        return visitados;
    }

    public List<Vertice> caminoMasCorto() {
        long inicio = System.nanoTime();
        int n = vertices.tamano();
        int[] dist = new int[n];
        boolean[] cerrado = new boolean[n];
        Map<Integer, Integer> predecesor = new HashMap<>();
        List<Vertice> visitados = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            dist[i] = Integer.MAX_VALUE;
        }
        dist[entradaId] = 0;

        while (true) {
            int u = -1;
            int mejorDist = Integer.MAX_VALUE;

            for (int id = 0; id < n; id++) {
                if (!cerrado[id] && dist[id] < mejorDist) {
                    mejorDist = dist[id];
                    u = id;
                }
            }

            if (u == -1 || mejorDist == Integer.MAX_VALUE) {
                break;
            }

            cerrado[u] = true;
            Vertice actual = vertices.obtener(u);
            visitados.add(actual);

            if (u == salidaId) {
                break;
            }

            for (int v = 0; v < n; v++) {
                int costo = matrizAdyacencia[u][v];
                if (costo > 0 && !cerrado[v] && dist[u] != Integer.MAX_VALUE) {
                    int nuevaDist = dist[u] + costo;
                    if (nuevaDist < dist[v]) {
                        dist[v] = nuevaDist;
                        predecesor.put(v, u);
                    }
                }
            }
        }

        List<Vertice> camino = reconstruirCamino(predecesor);
        boolean resuelto = !camino.isEmpty();
        long fin = System.nanoTime();

        this.ultimoCamino = camino;
        this.ultimaSolucionEncontrada = resuelto;
        this.ultimoTiempoNs = fin - inicio;
        return visitados;
    }

    public ResultadoAlgoritmo ejecutarConDetalle(String alg) {
        List<Vertice> orden;
        switch (alg) {
            case "DFS":
                orden = DFS();
                break;
            case "BFS":
                orden = BFS();
                break;
            case "DIJKSTRA":
                orden = caminoMasCorto();
                break;
            default:
                throw new IllegalArgumentException("Algoritmo no soportado: " + alg);
        }
        return new ResultadoAlgoritmo(alg, orden, new ArrayList<>(ultimoCamino),
                ultimaSolucionEncontrada, ultimoTiempoNs);
    }

}
