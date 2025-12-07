/*
 * Examen Parcial 3
 * Autor: Kevin Yalama
 * Fecha: 06-12-2025
 * Versión 1: Configuración básica de JAX-RS.
 * Versión 2: Se documenta la clase y se explica el rol del ApplicationPath.
 * Descripción: Clase de configuración principal de JAX-RS que define el
 *              prefijo "/api" para todos los servicios REST del sistema
 *              de gestión de pacientes.
 */

package com.hospital.config;                 // Paquete donde se agrupan las clases de configuración del backend.

import jakarta.ws.rs.ApplicationPath;        // Anotación para definir la ruta base de la API REST.
import jakarta.ws.rs.core.Application;       // Clase base de JAX-RS que representa la aplicación REST.

/**
 * Clase de configuración de JAX-RS.
 * Al extender de Application y usar @ApplicationPath, se indica a Jakarta EE
 * cuál será la URL base para los recursos REST.
 */
@ApplicationPath("/api")                     // Todos los endpoints REST quedarán bajo /api (ej: /api/pacientes).
public class JAXRSConfig extends Application {
    // No es necesario agregar métodos; la configuración se realiza solo con la anotación.
}
