/*
 * Examen Parcial 3
 * Autor: Kevin Yalama
 * Fecha: 06-12-2025
 * Versión 1: Implementación de operaciones CRUD básicas con JDBC.
 * Versión 2: Se añaden comentarios detallados y manejo de resultados.
 * Descripción: Clase DAO encargada de todas las operaciones de acceso a datos
 *              de la entidad Paciente (listar, buscar, crear, actualizar,
 *              activar y desactivar registros en la base de datos).
 */

package com.hospital.dao;                             // Paquete de acceso a datos (DAO).

import com.hospital.model.Paciente;                  // Modelo JavaBean que representa la tabla pacientes.

import java.sql.*;                                   // Clases JDBC: Connection, PreparedStatement, ResultSet, etc.
import java.util.ArrayList;                          // Implementación de lista dinámica.
import java.util.List;                               // Interfaz List para colecciones ordenadas.

/**
 * Clase DAO para la entidad Paciente.
 * Encapsula toda la lógica de acceso a la base de datos usando JDBC.
 */
public class PacienteDAO {

    /**
     * Lista todos los pacientes de la base de datos.
     *
     * @return Lista de objetos Paciente con la información de cada registro.
     */
    public List<Paciente> listarTodos() {
        List<Paciente> lista = new ArrayList<>();    // Lista donde se almacenarán los pacientes recuperados.

        // Consulta SQL para obtener todos los campos necesarios de la tabla pacientes.
        String sql = "SELECT id, nombre, correo, edad, direccion, cedula, activo FROM pacientes";

        // try-with-resources: garantiza que la conexión, el PreparedStatement y el ResultSet se cierren automáticamente.
        try (Connection con = ConexionBD.getConexion();          // Obtiene una conexión a MySQL.
             PreparedStatement ps = con.prepareStatement(sql);   // Crea un PreparedStatement para la consulta.
             ResultSet rs = ps.executeQuery()) {                 // Ejecuta la consulta y obtiene el ResultSet.

            // Recorre cada fila del ResultSet.
            while (rs.next()) {
                Paciente p = new Paciente();                     // Crea un nuevo objeto Paciente.

                // Mapea cada columna de la fila actual a un atributo del objeto Paciente.
                p.setId(rs.getInt("id"));
                p.setNombre(rs.getString("nombre"));
                p.setCorreo(rs.getString("correo"));
                p.setEdad(rs.getInt("edad"));
                p.setDireccion(rs.getString("direccion"));
                p.setCedula(rs.getString("cedula"));
                p.setActivo(rs.getBoolean("activo"));

                // Agrega el paciente construido a la lista.
                lista.add(p);
            }

        } catch (SQLException e) {
            // Si ocurre un error de SQL, se imprime la pila para depuración.
            e.printStackTrace();
        }

        // Devuelve la lista (puede estar vacía si no hay registros).
        return lista;
    }

    /**
     * Busca un paciente por su ID.
     *
     * @param id Identificador único del paciente.
     * @return Paciente si existe, o null si no se encontró.
     */
    public Paciente buscarPorId(int id) {
        // Consulta SQL con un parámetro para filtrar por id.
        String sql = "SELECT id, nombre, correo, edad, direccion, cedula, activo " +
                "FROM pacientes WHERE id = ?";

        try (Connection con = ConexionBD.getConexion();          // Abre la conexión.
             PreparedStatement ps = con.prepareStatement(sql)) { // Prepara la sentencia.

            // Sustituye el marcador ? por el valor de id.
            ps.setInt(1, id);

            // Ejecuta la consulta.
            try (ResultSet rs = ps.executeQuery()) {
                // Si hay una fila, se construye el objeto Paciente.
                if (rs.next()) {
                    Paciente p = new Paciente();
                    p.setId(rs.getInt("id"));
                    p.setNombre(rs.getString("nombre"));
                    p.setCorreo(rs.getString("correo"));
                    p.setEdad(rs.getInt("edad"));
                    p.setDireccion(rs.getString("direccion"));
                    p.setCedula(rs.getString("cedula"));
                    p.setActivo(rs.getBoolean("activo"));
                    return p;                                  // Devuelve el paciente encontrado.
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Si no hubo resultados o ocurrió un error, devuelve null.
        return null;
    }

    /**
     * Inserta un nuevo paciente en la base de datos.
     *
     * @param p Objeto Paciente con los datos a guardar.
     * @return true si la inserción fue exitosa, false en caso contrario.
     */
    public boolean crear(Paciente p) {
        // Consulta SQL de inserción. La columna 'activo' usa el DEFAULT (1) definido en la base.
        String sql = "INSERT INTO pacientes (nombre, correo, edad, direccion, cedula) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion();                          // Abre la conexión.
             PreparedStatement ps = con.prepareStatement(sql,                    // Prepara la sentencia.
                     Statement.RETURN_GENERATED_KEYS)) {                         // Indica que se quieren obtener las llaves generadas (id).

            // Asigna los valores a cada parámetro de la sentencia preparada.
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCorreo());
            ps.setInt   (3, p.getEdad());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getCedula());

            // Ejecuta la sentencia de inserción.
            int filas = ps.executeUpdate();

            // Si se afectó al menos 1 fila, la inserción fue exitosa.
            if (filas > 0) {
                // Recupera la llave generada automáticamente (id).
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        p.setId(rs.getInt(1));        // Asigna el id generado al objeto Paciente.
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            // Aquí se puede ver, por ejemplo, un error de cédula duplicada.
            e.printStackTrace();
        }

        // Si no se insertó ninguna fila o hubo error, devuelve false.
        return false;
    }

    /**
     * Actualiza un paciente existente en la base de datos.
     *
     * @param p Paciente con los nuevos datos (incluye el id).
     * @return true si se actualizó al menos un registro, false si no.
     */
    public boolean actualizar(Paciente p) {
        // Consulta SQL de actualización con todos los campos y el id en la cláusula WHERE.
        String sql = "UPDATE pacientes SET nombre = ?, correo = ?, edad = ?, " +
                "direccion = ?, cedula = ?, activo = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConexion();          // Abre la conexión.
             PreparedStatement ps = con.prepareStatement(sql)) { // Prepara la sentencia.

            // Asigna los valores al PreparedStatement en el orden de la consulta.
            ps.setString (1, p.getNombre());
            ps.setString (2, p.getCorreo());
            ps.setInt    (3, p.getEdad());
            ps.setString (4, p.getDireccion());
            ps.setString (5, p.getCedula());
            ps.setBoolean(6, p.isActivo());
            ps.setInt    (7, p.getId());

            // Ejecuta la actualización y devuelve true si se modificó al menos una fila.
            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Cambia el estado de un paciente (activo/inactivo).
     *
     * @param id     Id del paciente al que se le cambia el estado.
     * @param activo Nuevo valor del campo 'activo'.
     * @return true si se actualizó el registro, false en caso contrario.
     */
    public boolean cambiarEstado(int id, boolean activo) {
        // Consulta de actualización solo para el campo 'activo'.
        String sql = "UPDATE pacientes SET activo = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConexion();          // Abre conexión.
             PreparedStatement ps = con.prepareStatement(sql)) { // Prepara sentencia.

            // Asigna valores a los parámetros.
            ps.setBoolean(1, activo);
            ps.setInt    (2, id);

            // Ejecuta y devuelve true si se afectó al menos una fila.
            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
