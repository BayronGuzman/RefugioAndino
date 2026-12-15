package cl.duoc.andes.service;

import cl.duoc.andes.dao.ClienteDAO;
import cl.duoc.andes.dao.EquipoDAO;
import cl.duoc.andes.dao.PersistenciaException;
import cl.duoc.andes.model.Carpa;
import cl.duoc.andes.model.Cliente;
import cl.duoc.andes.model.Equipo;
import cl.duoc.andes.model.Higienizable;
import cl.duoc.andes.model.Mochila;
import cl.duoc.andes.model.SacoDormir;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ArriendoService {

    public static final int MAX_EQUIPOS_POR_CLIENTE = 5;
    public static final int EQUIPOS_PARA_DESCUENTO = 3;
    public static final double DESCUENTO = 0.10;

    private final EquipoDAO equipoDao;
    private final ClienteDAO clienteDao;

    public ArriendoService(EquipoDAO equipoDao, ClienteDAO clienteDao) {
        this.equipoDao = equipoDao;
        this.clienteDao = clienteDao;
    }

    public List<Equipo> obtenerEquipos() throws PersistenciaException {
        return equipoDao.obtenerTodos();
    }

    public List<Cliente> obtenerClientes() throws PersistenciaException {
        return clienteDao.obtenerTodos();
    }

    public static int capacidad(String tipo) {
        if (Carpa.TIPO.equals(tipo)) {
            return 5;
        }
        if (SacoDormir.TIPO.equals(tipo)) {
            return 8;
        }
        return 6;
    }

    public void registrar(Equipo equipo) throws PersistenciaException {
        if (!Equipo.ESTADOS.get(0).equals(equipo.getEstado())) {
            throw new IllegalArgumentException("Un equipo nuevo debe registrarse en el estado " + Equipo.ESTADOS.get(0) + ".");
        }
        if (equipoDao.existeCodigo(equipo.getCodigo())) {
            throw new IllegalArgumentException("El código " + equipo.getCodigo() + " ya está registrado. Ingrese un código distinto.");
        }
        Cliente cliente = equipo.getCliente();
        boolean clienteNuevo = cliente.getId() == 0;
        if (clienteNuevo) {
            if (clienteDao.existeRut(cliente.getRut())) {
                throw new IllegalArgumentException("El cliente con RUT " + cliente.getRut() + " ya está registrado. Selecciónelo de la lista.");
            }
        } else {
            verificarLimiteDelCliente(cliente);
        }
        verificarCapacidadDelTipo(equipo.getTipo());

        if (clienteNuevo) {
            clienteDao.insertar(cliente);
        }
        try {
            equipoDao.insertar(equipo);
        } catch (PersistenciaException e) {
            if (clienteNuevo) {
                clienteDao.eliminar(cliente.getId());
                cliente.setId(0);
            }
            throw e;
        }
    }

    public void actualizar(Equipo nuevo) throws PersistenciaException {
        Equipo actual = obtenerExistente(nuevo.getId());
        validarModificable(actual, "editarse");
        if (!actual.getCodigo().equals(nuevo.getCodigo())) {
            throw new IllegalArgumentException("El código no puede modificarse una vez registrado.");
        }
        if (nuevo.getCliente().getId() == 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente ya registrado.");
        }
        // R1: solo puede mantenerse el estado actual o pasar al siguiente.
        if (!nuevo.getEstado().equals(actual.getEstado()) && !nuevo.getEstado().equals(actual.siguienteEstado())) {
            throw new IllegalArgumentException("El estado solo puede cambiar al siguiente en el orden definido: de "
                    + actual.getEstado() + " a " + actual.siguienteEstado() + ".");
        }
        if (nuevo.getCliente().getId() != actual.getCliente().getId()) {
            verificarLimiteDelCliente(nuevo.getCliente());
        }
        if (actual instanceof Higienizable previo && nuevo instanceof Higienizable siguiente) {
            siguiente.setHigienizado(previo.isHigienizado());
        }
        higienizarSiSeDevuelve(actual.getEstado(), nuevo);
        equipoDao.actualizar(nuevo);
    }

    public void avanzarEstado(Equipo seleccionado) throws PersistenciaException {
        Equipo equipo = obtenerExistente(seleccionado.getId());
        if (equipo.estaEnUltimoEstado()) {
            throw new IllegalArgumentException("El equipo " + equipo.getCodigo() + " ya está en el último estado ("
                    + equipo.getEstado() + ") y no puede avanzar.");
        }
        String anterior = equipo.getEstado();
        equipo.setEstado(equipo.siguienteEstado());
        higienizarSiSeDevuelve(anterior, equipo);
        equipoDao.actualizar(equipo);
    }

    public void eliminar(Equipo seleccionado) throws PersistenciaException {
        Equipo equipo = obtenerExistente(seleccionado.getId());
        validarModificable(equipo, "eliminarse");
        equipoDao.eliminar(equipo.getId());
    }

    public void validarModificable(Equipo equipo, String accion) {
        if (equipo.estaEnUltimoEstado()) {
            throw new IllegalArgumentException("El equipo " + equipo.getCodigo() + " está en el último estado ("
                    + equipo.getEstado() + ") y no puede " + accion + ".");
        }
    }

    public Map<Integer, Double> calcularValores(List<Equipo> equipos) {
        Map<Integer, Integer> cantidadPorCliente = new HashMap<>();
        for (Equipo equipo : equipos) {
            cantidadPorCliente.merge(equipo.getCliente().getId(), 1, Integer::sum);
        }
        Map<Integer, Double> valores = new HashMap<>();
        for (Equipo equipo : equipos) {
            double valor = equipo.calcularCostoArriendo();
            if (cantidadPorCliente.get(equipo.getCliente().getId()) >= EQUIPOS_PARA_DESCUENTO) {
                valor -= valor * DESCUENTO;
            }
            valores.put(equipo.getId(), Math.round(valor * 100.0) / 100.0);
        }
        return valores;
    }

    public List<Equipo> filtrar(List<Equipo> equipos, String criterio, String tipo) {
        String texto = criterio == null ? "" : criterio.trim().toLowerCase(Locale.ROOT);
        List<Equipo> resultado = new ArrayList<>();
        for (Equipo equipo : equipos) {
            boolean coincideTipo = tipo == null || equipo.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || equipo.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || equipo.getMarca().toLowerCase(Locale.ROOT).contains(texto)
                    || equipo.getCliente().getNombreCompleto().toLowerCase(Locale.ROOT).contains(texto)
                    || equipo.getCliente().getRut().toLowerCase(Locale.ROOT).contains(texto);
            if (coincideTipo && coincideTexto) {
                resultado.add(equipo);
            }
        }
        return resultado;
    }

    private void higienizarSiSeDevuelve(String estadoAnterior, Equipo equipo) {
        if (equipo instanceof Higienizable h && !"Devuelto".equals(estadoAnterior) && "Devuelto".equals(equipo.getEstado())) {
            h.setHigienizado(true);
        }
    }

    private Equipo obtenerExistente(int id) throws PersistenciaException {
        Equipo equipo = equipoDao.obtenerPorId(id);
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo seleccionado ya no existe en el sistema.");
        }
        return equipo;
    }

    private void verificarLimiteDelCliente(Cliente cliente) throws PersistenciaException {
        if (equipoDao.contarPorCliente(cliente.getId()) >= MAX_EQUIPOS_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + cliente.getNombreCompleto() + " ya tiene el máximo de "
                    + MAX_EQUIPOS_POR_CLIENTE + " equipos permitidos.");
        }
    }

    private void verificarCapacidadDelTipo(String tipo) throws PersistenciaException {
        String ultimo = Equipo.ESTADOS.get(Equipo.ESTADOS.size() - 1);
        int capacidad = capacidad(tipo);
        if (equipoDao.contarPorTipoExceptoEstado(tipo, ultimo) >= capacidad) {
            throw new IllegalArgumentException("No hay disponibilidad para arrendar más equipos de tipo " + tipo
                    + ": el máximo es " + capacidad + ", sin contar los que están en el estado " + ultimo + ".");
        }
    }
}
