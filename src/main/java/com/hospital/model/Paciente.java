/*
 * Examen Parcial 3
 * Autor: Kevin Yalama
 * Fecha: 06-12-2025
 * Versión 1: Definición básica del JavaBean Paciente.
 * Versión 2: Se documentan atributos y métodos de acceso.
 * Descripción: Representa la entidad Paciente como JavaBean, encapsulando
 *              los datos que se almacenan en la tabla pacientes de MySQL
 *              y se intercambian entre la lógica de negocio y la API REST.
 */

package com.hospital.model;         // Paquete donde se definen los modelos o entidades del dominio.

/**
 * JavaBean que modela la información de un paciente.
 * Incluye atributos privados, constructores, getters y setters.
 */
public class Paciente {

    // Identificador único del paciente (clave primaria en la BD).
    private int id;

    // Nombre completo del paciente.
    private String nombre;

    // Correo electrónico del paciente.
    private String correo;

    // Edad del paciente en años.
    private int edad;

    // Dirección de domicilio del paciente.
    private String direccion;

    // Número de cédula del paciente (debe ser único).
    private String cedula;

    // Indica si el paciente está activo (true) o inactivo (false).
    private boolean activo;

    /**
     * Constructor vacío requerido por JavaBeans y por algunos frameworks.
     */
    public Paciente() {}

    /**
     * Constructor con todos los campos, útil para crear objetos completos.
     */
    public Paciente(int id, String nombre, String correo, int edad,
                    String direccion, String cedula, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.edad = edad;
        this.direccion = direccion;
        this.cedula = cedula;
        this.activo = activo;
    }

    // Métodos getter y setter para cada atributo.

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
