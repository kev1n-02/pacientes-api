/*
 * Examen Parcial 3
 * Autor: Kevin Yalama
 * Fecha: 06-12-2025
 * Versión 1: Lógica básica para consumir la API de pacientes con Vue.
 * Versión 2: Se añaden validaciones de cédula, manejo de estados y comentarios.
 * Descripción: Lógica del frontend implementado con Vue 3 que permite
 *              listar, registrar, editar y cambiar el estado (activar /
 *              desactivar) de los pacientes consumiendo la API REST.
 */

// Extrae la función createApp del objeto global Vue (cargado desde CDN).
const { createApp } = Vue;

// Crea una nueva aplicación Vue asociada al elemento con id="app".
createApp({
    // data() define el estado reactivo de la aplicación.
    data() {
        return {
            // Lista de pacientes que se mostrará en la tabla.
            pacientes: [],
            // Objeto que representa los campos del formulario.
            form: {
                id: null,           // ID del paciente (solo se usa en edición).
                nombre: "",         // Nombre ingresado en el formulario.
                correo: "",         // Correo electrónico.
                edad: null,         // Edad numérica.
                direccion: "",      // Dirección del paciente.
                cedula: "",         // Número de cédula.
                activo: true        // Estado (true = activo, false = inactivo).
            },
            // Indica si el formulario está en modo edición (true) o creación (false).
            editando: false,
            // Texto del mensaje que se muestra al usuario (éxito o error).
            mensaje: "",
            // Tipo de mensaje: "ok" para éxito, "error" para mensajes de error.
            mensajeTipo: "ok",
        };
    },

    // Hook de ciclo de vida: se ejecuta cuando el componente ya está montado en el DOM.
    mounted() {
        // Al cargar la página se obtienen los pacientes desde la API.
        this.cargarPacientes();
    },

    // methods contiene las funciones que se usan desde la plantilla.
    methods: {
        /**
         * Obtiene la lista de pacientes desde el backend usando fetch.
         */
        async cargarPacientes() {
            try {
                // Llama a la API usando una ruta relativa: /api/pacientes
                // (el navegador la resuelve respecto al contexto actual del WAR).
                const resp = await fetch("api/pacientes");

                // Si la respuesta no es 200-299, lanza un error.
                if (!resp.ok) throw new Error("Error al listar pacientes");

                // Convierte el cuerpo de la respuesta JSON a un arreglo de objetos.
                this.pacientes = await resp.json();
            } catch (err) {
                console.error(err);
                this.mostrarMensaje("No se pudieron cargar los pacientes", "error");
            }
        },

        /**
         * Reinicia los campos del formulario y sale del modo edición.
         */
        resetFormulario() {
            this.form = {
                id: null,
                nombre: "",
                correo: "",
                edad: null,
                direccion: "",
                cedula: "",
                activo: true
            };
            this.editando = false;
        },

        /**
         * Carga los datos de un paciente en el formulario para editarlos.
         * @param paciente Paciente seleccionado desde la tabla.
         */
        cargarParaEditar(paciente) {
            // Usa el operador spread para clonar el objeto y no modificarlo por referencia.
            this.form = { ...paciente };
            // Activa el modo edición para mostrar el texto adecuado en el formulario.
            this.editando = true;
        },

        /**
         * Valida la cédula ecuatoriana con una regla más estricta:
         * - 10 dígitos numéricos.
         * - Provincia válida (01-24).
         * - Tercer dígito entre 0 y 5.
         * - Cálculo del dígito verificador usando el algoritmo oficial.
         */
        validarCedula() {
            const cedula = this.form.cedula ? this.form.cedula.trim() : "";

            // 1) Debe tener exactamente 10 dígitos numéricos.
            if (!/^\d{10}$/.test(cedula)) return false;

            // 2) Validar provincia (01-24).
            const provincia = parseInt(cedula.substring(0, 2), 10);
            if (provincia < 1 || provincia > 24) return false;

            // 3) Tercer dígito (0-5) persona natural.
            const tercer = parseInt(cedula[2], 10);
            if (tercer < 0 || tercer > 5) return false;

            // 4) Validación del dígito verificador.
            const coef = [2, 1, 2, 1, 2, 1, 2, 1, 2];  // Coeficientes para cada posición.
            let suma = 0;

            for (let i = 0; i < 9; i++) {
                let valor = parseInt(cedula[i], 10) * coef[i]; // Se multiplica el dígito por el coeficiente.
                if (valor >= 10) valor -= 9;                   // Si es >= 10, se resta 9.
                suma += valor;                                 // Se acumula la suma.
            }

            // Se calcula el dígito verificador esperado.
            const digitoCalculado = (10 - (suma % 10)) % 10;
            const digitoReal = parseInt(cedula[9], 10);        // Último dígito de la cédula.

            // La cédula es válida solo si los dígitos coinciden.
            return digitoCalculado === digitoReal;
        },

        /**
         * Crea o actualiza un paciente según el modo actual (creación/edición).
         */
        async guardarPaciente() {
            // Primero se valida la cédula usando el método anterior.
            if (!this.validarCedula()) {
                this.mostrarMensaje("La cédula no es válida según el formato ecuatoriano", "error");
                return;
            }

            try {
                // Determina si se está editando (actualización) o creando un nuevo paciente.
                const esEdicion = this.editando && this.form.id != null;

                // Construye la URL según sea creación o actualización.
                const url = esEdicion
                    ? `api/pacientes/${this.form.id}`  // PUT api/pacientes/{id}
                    : "api/pacientes";                 // POST api/pacientes

                // Método HTTP correspondiente.
                const metodo = esEdicion ? "PUT" : "POST";

                // Clonamos el objeto form para evitar modificarlo accidentalmente.
                const payload = { ...this.form };

                // En creación no se debe enviar el campo id (la BD lo genera).
                if (!esEdicion) {
                    delete payload.id;
                }

                // Se hace la petición HTTP con fetch.
                const resp = await fetch(url, {
                    method: metodo,
                    headers: {
                        "Content-Type": "application/json"   // Indicamos que el cuerpo es JSON.
                    },
                    body: JSON.stringify(payload)           // Convertimos el objeto a JSON.
                });

                // Si la respuesta no es exitosa, leemos el mensaje y lanzamos un error.
                if (!resp.ok) {
                    const errorText = await resp.text();
                    throw new Error(errorText || "Error al guardar paciente");
                }

                // Se muestra un mensaje de éxito personalizado.
                this.mostrarMensaje(
                    esEdicion ? "Paciente actualizado correctamente" : "Paciente registrado correctamente",
                    "ok"
                );

                // Se limpia el formulario y se recarga la lista de pacientes.
                this.resetFormulario();
                this.cargarPacientes();

            } catch (err) {
                console.error(err);
                this.mostrarMensaje("No se pudo guardar el paciente", "error");
            }
        },

        /**
         * Cambia el estado de un paciente (activo/inactivo) llamando a los
         * endpoints PUT /api/pacientes/{id}/activar o /desactivar.
         */
        async toggleEstado(paciente) {
            const id = paciente.id;                           // ID del paciente.
            const accion = paciente.activo ? "desactivar" : "activar"; // Determina la acción.

            try {
                // Construye la URL con la acción correspondiente.
                const resp = await fetch(`api/pacientes/${id}/${accion}`, {
                    method: "PUT"                             // Método HTTP PUT.
                });

                if (!resp.ok) throw new Error("Error al cambiar estado");

                // Muestra un mensaje de éxito según la acción realizada.
                this.mostrarMensaje(
                    paciente.activo ? "Paciente desactivado" : "Paciente activado",
                    "ok"
                );

                // Vuelve a cargar la lista para ver el cambio reflejado.
                this.cargarPacientes();
            } catch (err) {
                console.error(err);
                this.mostrarMensaje("No se pudo cambiar el estado", "error");
            }
        },

        /**
         * Muestra un mensaje temporal (éxito o error) en la interfaz.
         * @param texto Texto del mensaje.
         * @param tipo  "ok" o "error".
         */
        mostrarMensaje(texto, tipo) {
            this.mensaje = texto;          // Asigna el mensaje a mostrar.
            this.mensajeTipo = tipo;       // Define el tipo (afecta al estilo CSS).

            // Después de 3 segundos se borra el mensaje automáticamente.
            setTimeout(() => {
                this.mensaje = "";
            }, 3000);
        }
    }
}).mount("#app");                             // Monta la app de Vue en el elemento con id="app".
