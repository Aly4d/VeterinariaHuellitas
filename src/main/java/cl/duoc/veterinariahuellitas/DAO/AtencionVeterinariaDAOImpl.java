package cl.duoc.veterinariahuellitas.DAO;

import cl.duoc.veterinariahuellitas.conexion.ConexionBD;
import cl.duoc.veterinariahuellitas.model.AtencionVeterinaria;
import cl.duoc.veterinariahuellitas.model.ConsultaMedica;
import cl.duoc.veterinariahuellitas.model.Peluqueria;

import java.sql.*;
import java.util.List;


public class AtencionVeterinariaDAOImpl implements  AtencionVeterinariaDAO {

    @Override
    public List<AtencionVeterinaria> obtenerTodos() throws PersistenciaException {
        return List.of();
    }

    @Override
    public void insertar(AtencionVeterinaria atencion) throws PersistenciaException {

    }

    @Override
    public void actualizar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql ="update atencion_veterinaria" +
                    "set rut_tutor = ?, nombre_tutor = ?, telefono_tutor = ?, " +
                    "nombre_mascota = ?, especie = ?, peso = ?, edad = ?, " +
                    "estado = ?, costo_total = ?, especialidad = ?, " +
                    "requiere_examenes = ?, servicio = ?, tamano = ? " +
                    "where codigo = ?";

        try (Connection cnx = ConexionBD.getConexion();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, atencion.getTutor().getRut());
            sentencia.setString(2, atencion.getTutor().getNombreCompleto());
            sentencia.setString(3, atencion.getTutor().getTelefono());
            sentencia.setString(4, atencion.getNombreMascota());
            sentencia.setString(5, atencion.getEspecie());
            sentencia.setDouble(6, atencion.getPeso());
            sentencia.setInt(7, atencion.getEdad());
            sentencia.setString(8, atencion.getEstado());
            sentencia.setDouble(9, atencion.calcularCosto());

            if (atencion instanceof ConsultaMedica) {
                ConsultaMedica cm = (ConsultaMedica) atencion;
                sentencia.setString(10, cm.getEspecialidad());
                sentencia.setBoolean(11, cm.isExamenes());
                sentencia.setNull(12, Types.VARCHAR);
                sentencia.setNull(13, Types.VARCHAR);

            } else if (atencion instanceof Peluqueria) {
                Peluqueria pel = (Peluqueria) atencion;
                sentencia.setNull(10, Types.VARCHAR);
                sentencia.setBoolean(11, false);
                sentencia.setString(12, pel.getServicio());
                sentencia.setString(13, pel.getTamano());

            } else {
                throw new PersistenciaException("Tipo de atención veterinaria no válido.");
            }

            sentencia.setString(14, atencion.getCodigo());
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }



    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "delete from atencion_veterinaria where codigo = ?";

        try (Connection cnx = ConexionBD.getConexion();
             PreparedStatement sentencia = cnx.prepareStatement(sql)){

            sentencia.setString(1, codigo);
            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }
}
