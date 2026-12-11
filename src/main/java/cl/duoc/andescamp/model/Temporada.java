package cl.duoc.andescamp.model;

/** Temporada de uso de una carpa. */
public enum Temporada {
    VERANO("Verano"),
    INVIERNO("Invierno"),
    TODO_EL_ANIO("Todo el año");

    private final String etiqueta;

    Temporada(String etiqueta) {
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
