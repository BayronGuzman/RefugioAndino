package cl.duoc.andes.model;

import java.util.List;

public abstract class Equipo {

    public static final List<String> ESTADOS = List.of("Reservado", "En arriendo", "Devuelto", "Finalizado");

    private int id;
    private String codigo;
    private String marca;
    private int diasArriendo;
    private String estado;
    private Cliente cliente;

    protected Equipo(String codigo, String marca, int diasArriendo, Cliente cliente) {
        setCodigo(codigo);
        setMarca(marca);
        setDiasArriendo(diasArriendo);
        setCliente(cliente);
        this.estado = ESTADOS.get(0);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (id != 0) {
            throw new IllegalArgumentException("El código no puede modificarse una vez registrado.");
        }
        String texto = codigo == null ? "" : codigo.trim().toUpperCase();
        String prefijo = getPrefijoCodigo();
        if (!texto.matches(prefijo + "-[0-9]{4}")) {
            throw new IllegalArgumentException("El código no es válido: debe tener el formato " + prefijo
                    + "-0000 (" + prefijo + ", un guion y 4 dígitos). Ejemplo: " + prefijo + "-0012.");
        }
        this.codigo = texto;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        if (marca.trim().length() > 30) {
            throw new IllegalArgumentException("La marca no puede superar los 30 caracteres.");
        }
        this.marca = marca.trim();
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < 1 || diasArriendo > 30) {
            throw new IllegalArgumentException("Los días de arriendo deben estar entre 1 y 30.");
        }
        this.diasArriendo = diasArriendo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser uno de estos: " + String.join(", ", ESTADOS) + ".");
        }
        this.estado = estado;
    }

    public boolean estaEnUltimoEstado() {
        return estado.equals(ESTADOS.get(ESTADOS.size() - 1));
    }

    public String siguienteEstado() {
        int posicion = ESTADOS.indexOf(estado);
        return posicion == ESTADOS.size() - 1 ? null : ESTADOS.get(posicion + 1);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar el equipo a un cliente (seleccione uno o registre uno nuevo).");
        }
        this.cliente = cliente;
    }

    protected static String validarOpcion(String valor, String campo, List<String> opciones) {
        if (valor != null) {
            for (String opcion : opciones) {
                if (opcion.equalsIgnoreCase(valor.trim())) {
                    return opcion;
                }
            }
        }
        throw new IllegalArgumentException(campo + " debe ser una de estas opciones: " + String.join(", ", opciones) + ".");
    }

    protected abstract String getPrefijoCodigo();
    public abstract String getTipo();
    public abstract double calcularCostoArriendo();
}
