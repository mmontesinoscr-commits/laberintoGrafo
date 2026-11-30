package laberinto;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Laberinto laberintoActual = null;
        Grafo.ResultadoAlgoritmo resDFS = null;
        Grafo.ResultadoAlgoritmo resBFS = null;
        Grafo.ResultadoAlgoritmo resDijkstra = null;

        boolean salir = false;
        while (!salir) {
            imprimirMenu();
            System.out.print("Elige una opcion: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    System.out.print("Ingresa la ruta del archivo del laberinto: ");
                    String ruta = sc.nextLine().trim();
                    try {
                        Laberinto nuevo = Laberinto.cargarDesdeArchivo(ruta);
                        laberintoActual = nuevo;
                        resDFS = null;
                        resBFS = null;
                        resDijkstra = null;
                        System.out.println("Laberinto cargado correctamente. Resultados previos descartados.");
                    } catch (Exception e) {
                        System.out.println("Error al cargar el laberinto: " + e.getMessage());
                        System.out.println("Se conserva el laberinto anterior.");
                    }
                    break;

                case "2":
                    if (laberintoActual == null) {
                        System.out.println("Primero debes cargar un laberinto (opcion 1).");
                        break;
                    }
                    resDFS = laberintoActual.getGrafo().ejecutarConDetalle("DFS");
                    ejecutarPasoAPaso(laberintoActual, resDFS, sc);
                    System.out.println("Tiempo DFS: " + resDFS.tiempoNs + " ns");
                    break;

                case "3":
                    if (laberintoActual == null) {
                        System.out.println("Primero debes cargar un laberinto (opcion 1).");
                        break;
                    }
                    resBFS = laberintoActual.getGrafo().ejecutarConDetalle("BFS");
                    ejecutarPasoAPaso(laberintoActual, resBFS, sc);
                    System.out.println("Tiempo BFS: " + resBFS.tiempoNs + " ns");
                    break;

                case "4":
                    if (laberintoActual == null) {
                        System.out.println("Primero debes cargar un laberinto (opcion 1).");
                        break;
                    }
                    resDijkstra = laberintoActual.getGrafo().ejecutarConDetalle("DIJKSTRA");
                    ejecutarPasoAPaso(laberintoActual, resDijkstra, sc);
                    System.out.println("Tiempo Dijkstra: " + resDijkstra.tiempoNs + " ns");
                    break;

                case "5":
                    if (laberintoActual == null) {
                        System.out.println("Primero debes cargar un laberinto (opcion 1).");
                        break;
                    }
                    if (resDFS == null) {
                        resDFS = laberintoActual.getGrafo().ejecutarConDetalle("DFS");
                    }
                    if (resBFS == null) {
                        resBFS = laberintoActual.getGrafo().ejecutarConDetalle("BFS");
                    }
                    if (resDijkstra == null) {
                        resDijkstra = laberintoActual.getGrafo().ejecutarConDetalle("DIJKSTRA");
                    }

                    mostrarResumenComparativo(resDFS, resBFS, resDijkstra);
                    laberintoActual.imprimirSolucionEstatica(
                            resDFS.nombre, resDFS.ordenVisita, resDFS.camino, resDFS.haySolucion, resDFS.tiempoNs
                    );
                    laberintoActual.imprimirSolucionEstatica(
                            resBFS.nombre, resBFS.ordenVisita, resBFS.camino, resBFS.haySolucion, resBFS.tiempoNs
                    );
                    laberintoActual.imprimirSolucionEstatica(
                            resDijkstra.nombre, resDijkstra.ordenVisita, resDijkstra.camino, resDijkstra.haySolucion, resDijkstra.tiempoNs
                    );
                    break;

                case "6":
                    salir = true;
                    System.out.println("Saliendo del programa...");
                    break;

                default:
                    System.out.println("Opcion no valida. Intenta de nuevo.");
                    break;
            }
        }

        sc.close();
    }

    private static void imprimirMenu() {
        System.out.println("\n=== MENU PRINCIPAL ===");
        System.out.println("1. Cargar laberinto");
        System.out.println("2. Resolver laberinto con DFS");
        System.out.println("3. Resolver laberinto con BFS");
        System.out.println("4. Resolver laberinto con Dijkstra (camino mas corto)");
        System.out.println("5. Mostrar las tres soluciones");
        System.out.println("6. Salir");
    }

    private static void ejecutarPasoAPaso(Laberinto lab, Grafo.ResultadoAlgoritmo res, Scanner sc) {
        System.out.print("Modo de avance: [T]ecla (ENTER) o [P]ausa en ms: ");
        String modo = sc.nextLine().trim().toUpperCase();
        long pausaMs = 0L;
        if ("P".equals(modo)) {
            System.out.print("Milisegundos de pausa entre pasos: ");
            try {
                pausaMs = Math.max(0L, Long.parseLong(sc.nextLine().trim()));
            } catch (NumberFormatException e) {
                System.out.println("Valor invalido, se usara avance por tecla.");
                pausaMs = 0L;
            }
        }
        lab.despliegaLaberinto(res.ordenVisita, true, pausaMs, sc);
    }

    private static void mostrarResumenComparativo(Grafo.ResultadoAlgoritmo d,
                                                  Grafo.ResultadoAlgoritmo b,
                                                  Grafo.ResultadoAlgoritmo dj) {
        System.out.println("\n=== COMPARACION DE RESULTADOS ===");
        System.out.printf("%-10s | %-10s | %-12s | %-12s | %-15s%n",
                "Algoritmo", "Solucion", "Visitados", "Movimientos", "Tiempo (ns)");
        System.out.println("-----------+------------+--------------+--------------+----------------");
        imprimirFila(d);
        imprimirFila(b);
        imprimirFila(dj);
    }

    private static void imprimirFila(Grafo.ResultadoAlgoritmo r) {
        String sol = r.haySolucion ? "Si" : "No";
        String mov = r.haySolucion ? String.valueOf(r.longitudMovimientos()) : "N/A";
        System.out.printf("%-10s | %-10s | %-12d | %-12s | %-15d%n",
                r.nombre, sol, r.ordenVisita.size(), mov, r.tiempoNs);
    }
}