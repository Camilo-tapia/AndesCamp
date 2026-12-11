package cl.duoc.andescamp.model;

import cl.duoc.andescamp.exception.ValidacionException;

/** Tipos de equipo que se arriendan. */
public enum TipoEquipo {
    CARPA(1, "Carpa", "carpas", "CAR"),
    SACO_DORMIR(2, "Saco de dormir", "sacos de dormir", "SAC"),
    COCINILLA(3, "Cocinilla", "cocinillas", "COC");

    private final int id;
    private final String etiqueta;
    private final String plural;
    private final String prefijo;

    TipoEquipo(int id, String etiqueta, String plural, String prefijo) {
        this.id = id;
        this.etiqueta = etiqueta;
        this.plural = plural;
        this.prefijo = prefijo;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPlural() {
        return plural;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public static TipoEquipo desdeId(int id) {
        for (TipoEquipo tipo : values()) {
            if (tipo.id == id) {
                return tipo;
            }
        }
        throw new ValidacionException("Tipo de equipo: el id " + id + " no existe.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
