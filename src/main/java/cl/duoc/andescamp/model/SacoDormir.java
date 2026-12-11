package cl.duoc.andescamp.model;

import cl.duoc.andescamp.util.Validaciones;

/** Saco de dormir arrendable, según temperatura mínima. */
public class SacoDormir extends EquipoCamping implements Higienizable {

    private int temperaturaMinima;
    private Relleno relleno;

    public SacoDormir(String codigo, String marca, int anioCompra, int diasArriendo, Cliente cliente,
                      int temperaturaMinima, Relleno relleno) {
        super(TipoEquipo.SACO_DORMIR, codigo, marca, anioCompra, diasArriendo, cliente);
        setTemperaturaMinima(temperaturaMinima);
        setRelleno(relleno);
    }

    public int getTemperaturaMinima() {
        return temperaturaMinima;
    }

    public final void setTemperaturaMinima(int temperaturaMinima) {
        this.temperaturaMinima = Validaciones.enteroEnRango(temperaturaMinima, -20, 15, "Temperatura mínima");
    }

    public Relleno getRelleno() {
        return relleno;
    }

    public final void setRelleno(Relleno relleno) {
        this.relleno = Validaciones.opcionObligatoria(relleno, "Relleno");
    }

    @Override
    public double calcularCostoDiario() {
        return 4000 + (temperaturaMinima < -5 ? 1000 : 0);
    }

    @Override
    public boolean requiereLimpiezaProfunda() {
        return getDiasArriendo() >= 5 || relleno == Relleno.PLUMA;
    }
}
