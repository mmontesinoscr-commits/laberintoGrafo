package laberinto;

public class Arcos {
    private final int origenId;
    private final int destinoId;
    private final int costo;

    public Arcos(int origenId, int destinoId, int costo) {
        this.origenId = origenId;
        this.destinoId = destinoId;
        this.costo = costo;
    }

    public int getOrigenId() {
        return origenId;
    }

    public int getDestinoId() {
        return destinoId;
    }

    public int getCosto() {
        return costo;
    }
}
