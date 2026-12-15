package cl.duoc.andes.model;

public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        String texto = rut == null ? "" : rut.trim().replace(".", "").toUpperCase();
        if (!texto.matches("[0-9]{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT no es válido: use el formato 12345678-9 (con guion).");
        }
        String cuerpo = texto.substring(0, texto.length() - 2);
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        if (texto.charAt(texto.length() - 1) != esperado) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no corresponde. Revise el número.");
        }
        this.rut = texto;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        String texto = nombreCompleto.trim();
        if (texto.length() > 60 || !texto.matches("[\\p{L}.'-]+( [\\p{L}.'-]+)+")) {
            throw new IllegalArgumentException("El nombre completo debe incluir nombre y apellido, solo con letras y espacios (máximo 60 caracteres).");
        }
        this.nombreCompleto = texto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String texto = telefono == null ? "" : telefono.trim();
        if (!texto.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos, solo números.");
        }
        this.telefono = texto;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Cliente cliente && rut.equals(cliente.rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
