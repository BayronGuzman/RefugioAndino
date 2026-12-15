package cl.duoc.andes.model;

import java.util.List;

public class SacoDormir extends Equipo implements Higienizable {

    public static final String TIPO = "Saco de dormir";
    public static final String PREFIJO = "SAC";
    public static final List<String> RELLENOS = List.of("Pluma", "Sintético");
    private static final double TARIFA_BASE = 3500;
    private static final double RECARGO_FRIO = 2500;
    private static final double RECARGO_PLUMA = 1000;

    private int confort;
    private String relleno;
    private boolean higienizado;

    public SacoDormir(String codigo, String marca, int diasArriendo, Cliente cliente, int confort, String relleno) {
        super(codigo, marca, diasArriendo, cliente);
        setConfort(confort);
        setRelleno(relleno);
    }


    public int getConfort() {
        return confort;
    }

    public void setConfort(int confort) {
        if (confort < -30 || confort > 10) {
            throw new IllegalArgumentException("La temperatura de confort debe estar entre -30 y 10 °C.");
        }
        this.confort = confort;
    }

    public String getRelleno() {
        return relleno;
    }

    public void setRelleno(String relleno) {
        this.relleno = validarOpcion(relleno, "El relleno", RELLENOS);
    }

    @Override
    public boolean isHigienizado() {
        return higienizado;
    }

    @Override
    public void setHigienizado(boolean higienizado) {
        this.higienizado = higienizado;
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
        double tarifaDiaria = TARIFA_BASE;
        if (confort <= -10) {
            tarifaDiaria += RECARGO_FRIO;
        }
        if ("Pluma".equals(relleno)) {
            tarifaDiaria += RECARGO_PLUMA;
        }
        return tarifaDiaria * getDiasArriendo();
    }
}
