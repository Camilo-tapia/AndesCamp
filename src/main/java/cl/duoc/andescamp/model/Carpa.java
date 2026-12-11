package cl.duoc.andescamp.model;

import cl.duoc.andescamp.util.Validaciones;

/** Carpa arrendable, según capacidad de personas. */
public class Carpa extends EquipoCamping implements Higienizable {

    private int capacidad;
    private Temporada temporada;

    public Carpa(String codigo, String marca, int anioCompra, int diasArriendo, Cliente cliente,
                 int capacidad, Temporada temporada) {
        super(TipoEquipo.CARPA, codigo, marca, anioCompra, diasArriendo, cliente);
        setCapacidad(capacidad);
        setTemporada(temporada);
    }

    public int getCapacidad() {
        return capacidad;
    }

    public final void setCapacidad(int capacidad) {
        this.capacidad = Validaciones.enteroEnRango(capacidad, 1, 8, "Capacidad");
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public final void setTemporada(Temporada temporada) {
        this.temporada = Validaciones.opcionObligatoria(temporada, "Temporada");
    }

    @Override
    public double calcularCostoDiario() {
        return 8000 + 1500 * Math.max(0, capacidad - 4);
    }

    @Override
    public boolean requiereLimpiezaProfunda() {
        return getDiasArriendo() >= 7 || temporada == Temporada.INVIERNO;
    }
}
