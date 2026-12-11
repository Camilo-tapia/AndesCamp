package cl.duoc.andescamp.model;

/** Combustible de una cocinilla. */
public enum Combustible {
    GAS("Gas"),
    PARAFINA("Parafina"),
    ALCOHOL("Alcohol");

    private final String etiqueta;

    Combustible(String etiqueta) {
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
