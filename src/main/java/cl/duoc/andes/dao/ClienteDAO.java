package cl.duoc.andes.dao;

import cl.duoc.andes.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    boolean existeRut(String rut) throws PersistenciaException;
}
