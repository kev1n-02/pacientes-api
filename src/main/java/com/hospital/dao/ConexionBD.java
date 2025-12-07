/*
 * Examen Parcial 3
 * Autor: Kevin Yalama
 * Fecha: 06-12-2025
 * Versión 1: Clase de conexión a MySQL con JDBC.
 * Versión 2: Se documentan los atributos, el bloque estático y el método de conexión.
 * Descripción: Proporciona un método centralizado para obtener conexiones JDBC
 *              hacia la base de datos MySQL que corre en Docker (hospitaldb).
 */

package com.hospital.dao;                           // Paquete para clases de acceso a datos (DAO).

import java.sql.Connection;                        // Representa la conexión física a la base de datos.
import java.sql.DriverManager;                     // Proporciona métodos estáticos para obtener conexiones JDBC.
import java.sql.SQLException;                      // Excepción que se lanza ante errores de SQL.

/**
 * Clase utilitaria para manejar la conexión a la base de datos.
 * Todas las clases DAO utilizan este método para conectarse a MySQL.
 */
public class ConexionBD {

    // URL de conexión a MySQL dentro del contenedor.
    // host: localhost, puerto: 3307 (mapeado desde Docker), base de datos: hospitaldb,
    // se desactiva SSL y se define la zona horaria.
    private static final String URL =
            "jdbc:mysql://localhost:3307/hospitaldb?useSSL=false&serverTimezone=UTC";

    // Usuario de la base de datos.
    private static final String USER = "root";

    // Contraseña del usuario de la base de datos.
    private static final String PASSWORD = "root123";

    // Bloque estático que se ejecuta una sola vez cuando la clase se carga en memoria.
    static {
        try {
            // Se registra el driver JDBC de MySQL para que DriverManager lo pueda usar.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Si el driver no se encuentra, se lanza una RuntimeException para detener la app.
            throw new RuntimeException("No se encontró el driver de MySQL", e);
        }
    }

    /**
     * Obtiene una nueva conexión hacia la base de datos.
     *
     * @return Objeto Connection listo para usar.
     * @throws SQLException si ocurre un error al crear la conexión.
     */
    public static Connection getConexion() throws SQLException {
        // DriverManager usa la URL, usuario y contraseña para establecer la conexión.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
