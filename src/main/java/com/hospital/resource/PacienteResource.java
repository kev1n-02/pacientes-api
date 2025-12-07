/*
 * Examen Parcial 3
 * Autor: Kevin Yalama
 * Fecha: 06-12-2025
 * Versión 1: Implementación de endpoints REST básicos para Paciente.
 * Versión 2: Se añaden validaciones, comentarios y mensajes de error claros.
 * Descripción: Recurso REST que expone los servicios de la API para gestionar
 *              pacientes. Permite listar, buscar por id, crear, actualizar,
 *              activar y desactivar registros a través de HTTP.
 */

package com.hospital.resource;                    // Paquete que agrupa los recursos REST de la aplicación.

import com.hospital.dao.PacienteDAO;             // DAO para acceder a la base de datos.
import com.hospital.model.Paciente;              // Modelo Paciente que será enviado/recibido en JSON.
import jakarta.ws.rs.*;                          // Anotaciones JAX-RS (@GET, @POST, @Path, etc.).
import jakarta.ws.rs.core.MediaType;             // Representación de tipos de contenido (application/json, etc.).
import jakarta.ws.rs.core.Response;              // Objeto de respuesta HTTP flexible.

import java.util.List;                           // Interfaz List para listas de pacientes.

/**
 * Recurso REST para la entidad Paciente.
 * Todas las rutas definidas aquí se expondrán bajo /api/pacientes
 * gracias a la combinación de JAXRSConfig (@ApplicationPath("/api"))
 * y @Path("/pacientes") en esta clase.
 */
@Path("/pacientes")                              // Ruta base para este recurso: /api/pacientes
@Produces(MediaType.APPLICATION_JSON)            // Todas las respuestas serán JSON.
@Consumes(MediaType.APPLICATION_JSON)            // Se espera JSON en el cuerpo de las peticiones.
public class PacienteResource {

    // DAO que realiza las operaciones contra la base de datos.
    private final PacienteDAO dao = new PacienteDAO();

    /**
     * Endpoint: GET /api/pacientes
     * Lista todos los pacientes.
     */
    @GET
    public List<Paciente> listar() {
        // Retorna directamente la lista de pacientes obtenida desde el DAO.
        return dao.listarTodos();
    }

    /**
     * Endpoint: GET /api/pacientes/{id}
     * Obtiene un paciente específico por su ID.
     */
    @GET
    @Path("/{id}")                                // Parte variable de la ruta (ej: /api/pacientes/1)
    public Response obtenerPorId(@PathParam("id") int id) {
        // Busca el paciente usando el DAO.
        Paciente p = dao.buscarPorId(id);

        // Si no existe, devolver 404 Not Found.
        if (p == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Si existe, devolver 200 OK con el paciente en el cuerpo.
        return Response.ok(p).build();
    }

    /**
     * Endpoint: POST /api/pacientes
     * Crea un nuevo paciente.
     */
    @POST
    public Response crear(Paciente p) {
        // Por defecto, se marca al paciente como activo al crearlo.
        p.setActivo(true);

        // Intenta insertar el registro en la base de datos.
        boolean ok = dao.crear(p);

        // Si algo falla (ej: cédula duplicada), devolver 400 Bad Request.
        if (!ok) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("No se pudo crear el paciente (revisa cédula única, datos obligatorios, etc.)")
                    .build();
        }

        // Si todo está bien, devolver 201 Created con el paciente creado.
        return Response.status(Response.Status.CREATED).entity(p).build();
    }

    /**
     * Endpoint: PUT /api/pacientes/{id}
     * Actualiza los datos de un paciente existente.
     */
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, Paciente p) {
        // Validar que el paciente exista antes de actualizar.
        Paciente existente = dao.buscarPorId(id);
        if (existente == null) {
            // Si no existe, 404 Not Found.
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Nos aseguramos de que el id del path se use como id del objeto.
        p.setId(id);

        // Intentamos actualizar en la BD.
        boolean ok = dao.actualizar(p);
        if (!ok) {
            // Si hubo algún problema, se devuelve 400 Bad Request.
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("No se pudo actualizar el paciente")
                    .build();
        }

        // Si todo salió bien, se devuelve 200 OK con el paciente actualizado.
        return Response.ok(p).build();
    }

    /**
     * Endpoint: PUT /api/pacientes/{id}/activar
     * Cambia el estado de un paciente a activo (true).
     */
    @PUT
    @Path("/{id}/activar")
    public Response activar(@PathParam("id") int id) {
        // Verifica primero que el paciente exista.
        Paciente existente = dao.buscarPorId(id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Llama al DAO para cambiar el estado a true.
        boolean ok = dao.cambiarEstado(id, true);
        if (!ok) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("No se pudo activar el paciente")
                    .build();
        }

        // Devuelve 200 OK sin cuerpo.
        return Response.ok().build();
    }

    /**
     * Endpoint: PUT /api/pacientes/{id}/desactivar
     * Cambia el estado de un paciente a inactivo (false).
     */
    @PUT
    @Path("/{id}/desactivar")
    public Response desactivar(@PathParam("id") int id) {
        // Verifica que el paciente exista.
        Paciente existente = dao.buscarPorId(id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Cambia el estado a false.
        boolean ok = dao.cambiarEstado(id, false);
        if (!ok) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("No se pudo desactivar el paciente")
                    .build();
        }

        // Devuelve 200 OK.
        return Response.ok().build();
    }
}
