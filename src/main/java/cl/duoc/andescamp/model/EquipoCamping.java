package cl.duoc.andescamp.model;

import cl.duoc.andescamp.util.Validaciones;

import java.time.Year;
import java.util.Objects;

/** Equipo de camping arrendado a un cliente. */
public abstract class EquipoCamping {

    private final TipoEquipo tipo;
    private final String codigo;
    private String marca;
    private int anioCompra;
    private int diasArriendo;
    private EstadoArriendo estado;
    private Cliente cliente;

    protected EquipoCamping(TipoEquipo tipo, String codigo, String marca, int anioCompra,
                            int diasArriendo, Cliente cliente) {
        this.tipo = Validaciones.opcionObligatoria(tipo, "Tipo de equipo");
        this.codigo = Validaciones.codigo(codigo, tipo);
        setMarca(marca);
        setAnioCompra(anioCompra);
        setDiasArriendo(diasArriendo);
        setCliente(cliente);
        this.estado = EstadoArriendo.RESERVADO;
    }

    public abstract double calcularCostoDiario();

    public double calcularCostoArriendo() {
        return calcularCostoDiario() * diasArriendo;
    }

    public double calcularCostoArriendo(int dias) {
        Validaciones.enteroEnRango(dias, 1, 30, "Días de arriendo");
        return calcularCostoDiario() * dias;
    }

    public TipoEquipo getTipo() {
        return tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        this.marca = Validaciones.textoObligatorio(marca, "Marca", 30);
    }

    public int getAnioCompra() {
        return anioCompra;
    }

    public final void setAnioCompra(int anioCompra) {
        this.anioCompra = Validaciones.enteroEnRango(anioCompra, 2015, Year.now().getValue(), "Año de compra");
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public final void setDiasArriendo(int diasArriendo) {
        this.diasArriendo = Validaciones.enteroEnRango(diasArriendo, 1, 30, "Días de arriendo");
    }

    public EstadoArriendo getEstado() {
        return estado;
    }

    public final void setEstado(EstadoArriendo estado) {
        this.estado = Validaciones.opcionObligatoria(estado, "Estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) {
        this.cliente = Validaciones.opcionObligatoria(cliente, "Cliente");
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof EquipoCamping)) {
            return false;
        }
        return codigo.equals(((EquipoCamping) otro).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
