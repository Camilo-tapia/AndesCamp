package cl.duoc.andescamp.model;

import cl.duoc.andescamp.util.Validaciones;

/** Cocinilla arrendable, según cantidad de quemadores. */
public class Cocinilla extends EquipoCamping {

    private Combustible combustible;
    private int quemadores;

    public Cocinilla(String codigo, String marca, int anioCompra, int diasArriendo, Cliente cliente,
                     Combustible combustible, int quemadores) {
        super(TipoEquipo.COCINILLA, codigo, marca, anioCompra, diasArriendo, cliente);
        setCombustible(combustible);
        setQuemadores(quemadores);
    }

    public Combustible getCombustible() {
        return combustible;
    }

    public final void setCombustible(Combustible combustible) {
        this.combustible = Validaciones.opcionObligatoria(combustible, "Combustible");
    }

    public int getQuemadores() {
        return quemadores;
    }

    public final void setQuemadores(int quemadores) {
        this.quemadores = Validaciones.enteroEnRango(quemadores, 1, 4, "Quemadores");
    }

    @Override
    public double calcularCostoDiario() {
        return 3500 + 800 * quemadores;
    }
}
