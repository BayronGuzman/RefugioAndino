package cl.duoc.andes.model;

import java.util.List;

public class Carpa extends Equipo implements Higienizable {

    public static final String TIPO = "Carpa";
    public static final String PREFIJO = "CAR";
    public static final List<String> TEMPORADAS = List.of("Verano", "Invierno", "Cuatro estaciones");
    private static final double TARIFA_BASE = 5000;
    private static final double TARIFA_POR_PERSONA = 1500;
    private static final double RECARGO = 0.2;

    private int personas;
    private String temporada;
    private boolean higienizado;

    public Carpa(String codigo, String marca, int diasArriendo, Cliente cliente, int personas, String temporada) {
        super(codigo, marca, diasArriendo, cliente);
        setPersonas(personas);
        setTemporada(temporada);
    }

    public int getPersonas() {
        return personas;
    }

    public void setPersonas(int personas) {
        if (personas < 1 || personas > 8) {
            throw new IllegalArgumentException("La capacidad de personas debe estar entre 1 y 8.");
        }
        this.personas = personas;
    }

    public String getTemporada() {
        return temporada;
    }

    public void setTemporada(String temporada) {
        this.temporada = validarOpcion(temporada, "La temporada", TEMPORADAS);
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
        double tarifaDiaria = TARIFA_BASE + TARIFA_POR_PERSONA * personas;
        if (!"Verano".equals(temporada)) {
            tarifaDiaria += tarifaDiaria * RECARGO;
        }
        return tarifaDiaria * getDiasArriendo();
    }
}
