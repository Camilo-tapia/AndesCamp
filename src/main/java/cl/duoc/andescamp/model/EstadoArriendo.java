package cl.duoc.andescamp.model;

import cl.duoc.andescamp.exception.ValidacionException;

/** Estados del arriendo, en orden de avance. */
public enum EstadoArriendo {
    RESERVADO(1, "Reservado"),
    ENTREGADO(2, "Entregado"),
    DEVUELTO(3, "Devuelto");

    private final int id;
    private final String etiqueta;

    EstadoArriendo(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoArriendo siguiente() {
        EstadoArriendo[] estados = values();
        int posicion = ordinal() + 1;
        return posicion < estados.length ? estados[posicion] : null;
    }

    public boolean puedeCambiarA(EstadoArriendo nuevo) {
        return nuevo == this || nuevo == siguiente();
    }

    public static EstadoArriendo desdeId(int id) {
        for (EstadoArriendo estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new ValidacionException("Estado de arriendo: el id " + id + " no existe.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
