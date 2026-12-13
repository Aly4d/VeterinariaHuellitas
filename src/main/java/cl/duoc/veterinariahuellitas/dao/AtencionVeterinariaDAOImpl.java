package cl.duoc.veterinariahuellitas.dao;

import cl.duoc.veterinariahuellitas.conexion.ConexionBD;
import cl.duoc.veterinariahuellitas.model.AtencionVeterinaria;
import cl.duoc.veterinariahuellitas.model.ConsultaMedica;
import cl.duoc.veterinariahuellitas.model.Peluqueria;
import cl.duoc.veterinariahuellitas.model.Tutor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class AtencionVeterinariaDAOImpl implements  AtencionVeterinariaDAO {

    @Override
    public List<AtencionVeterinaria> obtenerTodos() throws PersistenciaException {
        List<AtencionVeterinaria> atenciones = new ArrayList<>();
        String sql = "select * from atencion_veterinaria";

        try (Connection cnx = ConexionBD.getConexion();
             Statement sentencia = cnx.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {
            while (resultado.next()) {
                String codigo = resultado.getString("codigo");

                Tutor tutor = new Tutor(
                        resultado.getString("rut_tutor"),
                        resultado.getString("nombre_tutor"),
                        resultado.getString("telefono_tutor")
                );

                String nombreMascota = resultado.getString("nombre_mascota");
                String especie = resultado.getString("especie");
                String estado = resultado.getString("estado");
                int edad = resultado.getInt("edad");
                float peso = resultado.getFloat("peso");

                if (resultado.getInt("id_tipo") == 1) {
                    String especialidad = resultado.getString("especialidad");
                    boolean examenes = resultado.getBoolean("requiere_examenes");

                    ConsultaMedica cm = new ConsultaMedica(
                            codigo, nombreMascota, especie, estado,
                            edad, peso, tutor, especialidad, examenes
                    );
                    atenciones.add(cm);

                } else if (resultado.getInt("id_tipo") == 2) {
                    String servicio = resultado.getString("servicio");
                    String tamano = resultado.getString("tamano");

                    Peluqueria pel = new Peluqueria(
                            codigo, nombreMascota, especie, estado,
                            edad, peso, tutor, servicio, tamano
                    );
                    atenciones.add(pel);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }

        return atenciones;
    }

    @Override
    public void insertar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql = "insert into atencion_veterinaria " +
                "(id_tipo, codigo, rut_tutor, nombre_tutor, telefono_tutor, " +
                "nombre_mascota, especie, peso, edad, estado, costo_total, " +
                "especialidad, requiere_examenes, servicio, tamano) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cnx = ConexionBD.getConexion();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(2, atencion.getCodigo());
            sentencia.setString(3, atencion.getTutor().getRut());
            sentencia.setString(4, atencion.getTutor().getNombreCompleto());
            sentencia.setString(5, atencion.getTutor().getTelefono());
            sentencia.setString(6, atencion.getNombreMascota());
            sentencia.setString(7, atencion.getEspecie());
            sentencia.setFloat(8, atencion.getPeso());
            sentencia.setInt(9, atencion.getEdad());
            sentencia.setString(10, atencion.getEstado());
            sentencia.setDouble(11, atencion.calcularCosto());

            if (atencion instanceof ConsultaMedica) {
                ConsultaMedica cm = (ConsultaMedica) atencion;
                sentencia.setInt(1, 1);
                sentencia.setString(12, cm.getEspecialidad());
                sentencia.setBoolean(13, cm.isExamenes());
                sentencia.setNull(14, Types.VARCHAR);
                sentencia.setNull(15, Types.VARCHAR);

            } else if (atencion instanceof Peluqueria) {
                Peluqueria pel = (Peluqueria) atencion;
                sentencia.setInt(1, 2);
                sentencia.setNull(12, Types.VARCHAR);
                sentencia.setBoolean(13, false);
                sentencia.setString(14, pel.getServicio());
                sentencia.setString(15, pel.getTamano());

            } else {
                throw new PersistenciaException("Tipo de atención veterinaria no válido.");
            }

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sql ="update atencion_veterinaria " +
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
