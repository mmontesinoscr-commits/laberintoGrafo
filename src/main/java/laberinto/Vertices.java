package laberinto;

import java.util.Collection;
import java.util.Hashtable;

public class Vertices {
    private final Hashtable<Integer, Vertice> tabla;

    public Vertices() {
        this.tabla = new Hashtable<>();
    }

    public void agregar(Vertice v) {
        tabla.put(v.getId(), v);
    }

    public Vertice obtener(int id) {
        return tabla.get(id);
    }

    public boolean contiene(int id) {
        return tabla.containsKey(id);
    }

    public int tamano() {
        return tabla.size();
    }

    public Collection<Vertice> todos() {
        return tabla.values();
    }
}
