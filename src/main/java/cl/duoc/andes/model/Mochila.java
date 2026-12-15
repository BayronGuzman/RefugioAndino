package cl.duoc.andes.model;

import java.util.List;

public class Mochila extends Equipo {

    public static final String TIPO = "Mochila";
    public static final String PREFIJO = "MOC";
    public static final List<String> USOS = List.of("Trekking", "Alta montaña", "Escalada");
    private static final double TARIFA_BASE = 2000;
    private static final double TARIFA_POR_LITRO = 40;
    private static final double RECARGO_ALTA_MONTANA = 1500;

    private int litros;
    private String uso;

    public Mochila(String codigo, String marca, int diasArriendo, Cliente cliente, int litros, String uso) {
        super(codigo, marca, diasArriendo, cliente);
        setLitros(litros);
        setUso(uso);
    }

    public int getLitros() {
        return litros;
    }

    public void setLitros(int litros) {
        if (litros < 20 || litros > 100) {
            throw new IllegalArgumentException("La capacidad en litros debe estar entre 20 y 100.");
        }
        this.litros = litros;
    }

    public String getUso() {
        return uso;
    }

    public void setUso(String uso) {
        this.uso = validarOpcion(uso, "El uso", USOS);
    }

    @Override
    protected String getPrefijoCodigo() {
        return PREFIJO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoArriendo() {
        double tarifaDiaria = TARIFA_BASE + TARIFA_POR_LITRO * litros;
        if ("Alta montaña".equals(uso)) {
            tarifaDiaria += RECARGO_ALTA_MONTANA;
        }
        return tarifaDiaria * getDiasArriendo();
    }
}
