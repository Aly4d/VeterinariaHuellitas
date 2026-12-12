package cl.duoc.veterinariahuellitas.dao;


import cl.duoc.veterinariahuellitas.model.AtencionVeterinaria;

import java.util.List;

public interface AtencionVeterinariaDAO {

    List<AtencionVeterinaria> obtenerTodos() throws PersistenciaException;

    void insertar(AtencionVeterinaria atencion) throws PersistenciaException;

    void actualizar(AtencionVeterinaria atencion) throws PersistenciaException;

    void eliminar(String codigo ) throws PersistenciaException;

}
