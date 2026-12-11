package cl.duoc.andescamp.model;

/** Relleno de un saco de dormir. */
public enum Relleno {
    PLUMA("Pluma"),
    SINTETICO("Sintético");

    private final String etiqueta;

    Relleno(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
