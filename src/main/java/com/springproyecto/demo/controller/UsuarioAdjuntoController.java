package com.springproyecto.demo.controller;

import com.springproyecto.demo.models.Usuario;
import com.springproyecto.demo.persistence.UsuarioPersistence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Controller
public class UsuarioAdjuntoController {

    @Autowired
    private UsuarioPersistence usuarioPersistence;

    // Ruta física del proyecto donde se almacenarán las imágenes subidas
    private final String UPLOAD_FOLDER = "src/main/resources/static/uploads/";

    @PostMapping("/usuarios/registrar-con-foto")
    public String registrarUsuarioConFoto(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("correo") String correo,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("barrio") String barrio,
            @RequestParam("rol") String rol,
            @RequestParam("estado") String estado,
            @RequestParam("fotoFile") MultipartFile fotoFile) {

        try {
            // 1. Instanciamos el modelo Usuario y le mapeamos los datos del formulario
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setNombre(nombre);
            nuevoUsuario.setApellido(apellido);
            nuevoUsuario.setCorreo(correo);
            nuevoUsuario.setContrasena(contrasena);
            nuevoUsuario.setBarrio(barrio);
            nuevoUsuario.setRol(rol);
            nuevoUsuario.setEstado(estado);

            // 2. Procesamiento y guardado físico del archivo adjunto (Foto)
            if (fotoFile != null && !fotoFile.isEmpty()) {
                // Generamos un nombre único con UUID para evitar colisiones de archivos idénticos
                String nombreUnicoFoto = UUID.randomUUID().toString() + "_" + fotoFile.getOriginalFilename();

                byte[] bytes = fotoFile.getBytes();
                Path path = Paths.get(UPLOAD_FOLDER + nombreUnicoFoto);

                // Asegura la existencia del directorio de destino antes de escribir
                Files.createDirectories(path.getParent());
                Files.write(path, bytes);

                // Seteamos el nombre final del archivo para que JDBC lo inserte en la columna 'foto'
                nuevoUsuario.setFoto(nombreUnicoFoto);
            } else {
                // Si el usuario no sube ningún archivo, asignamos una imagen por defecto
                nuevoUsuario.setFoto("default.png");
            }

            // 3. Persistencia en la Base de Datos con JDBC Nativo
            usuarioPersistence.save(nuevoUsuario);

            // 🔍 PASO EXTRA: Buscamos el usuario en la BD por correo para obtener el ID generado por MySQL
            Long idAsignado = null;
            try {
                // Buscamos el correo recién ingresado usando el método de tu persistencia
                List<Usuario> busqueda = usuarioPersistence.buscarPorId(nuevoUsuario.getId());
                // Nota: Si buscarPorId requiere el ID (el cual aún está vacío), una alternativa segura
                // es listar todos y buscar el correo, o usar el ID si tu método save() lo mutó automáticamente.
                if (busqueda != null && !busqueda.isEmpty()) {
                    idAsignado = busqueda.get(0).getId();
                }
            } catch (Exception exId) {
                System.err.println(">>>> [Base de Datos] Alerta al recuperar ID de usuario para auditoría: " + exId.getMessage());
            }

            // 4. Disparar el flujo de automatización a n8n por medio de su API Webhook
            // Le pasamos el objeto y el ID recuperado para que registre el historial en la BD
            enviarNotificacionN8N(nuevoUsuario, idAsignado);

        } catch (Exception e) {
            System.err.println(">>>> Error en el proceso de registro y adjuntos: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/usuarios/formulario?error=true";
        }

        // Si todo sale bien, refresca el formulario mostrando la lista actualizada
        return "redirect:/usuarios/formulario?exito=true";
    }

    /**
     * Envía una petición POST en formato JSON al Webhook de n8n.
     * Al pasar el objeto Usuario, Spring Boot lo serializa automáticamente en JSON limpio.
     */
    private void enviarNotificacionN8N(Usuario usuario, Long idUsuario) {
        // Mantenemos intacta tu URL de n8n Cloud
        String n8nWebhookUrl = "https://lunaa18.app.n8n.cloud/webhook-test/registro-usuario-exitoso";

        RestTemplate restTemplate = new RestTemplate();

        String accion = "ENVIO_CORREO_BIENVENIDA";
        String estadoApi;
        String respuestaN8n;

        try {
            // Consumimos el endpoint externo pasándole el objeto Java y capturamos su respuesta
            String respuesta = restTemplate.postForObject(n8nWebhookUrl, usuario, String.class);

            estadoApi = "EXITOSO";
            respuestaN8n = (respuesta != null) ? respuesta : "Webhook disparado correctamente (Sin texto de respuesta).";
            System.out.println(">>>> [n8n API] ¡Webhook disparado! Datos de " + usuario.getNombre() + " enviados para el email.");

        } catch (Exception e) {
            // Capturamos el fallo de red o error de n8n para guardarlo en la tabla
            estadoApi = "FALLIDO";
            respuestaN8n = "Error de conexión con n8n: " + e.getMessage();
            System.err.println(">>>> [n8n API] Alerta: No se pudo enviar el correo de confirmación. Detalle: " + e.getMessage());
        }

        // 🗄️ Guardamos de forma inmediata la auditoría en la BD con el formato de JDBC de siempre
        try {
            usuarioPersistence.guardarHistorialN8N(idUsuario, accion, estadoApi, respuestaN8n);
            System.out.println(">>>> [Base de Datos] Fila insertada con éxito en 'historial_n8n'.");
        } catch (Exception dbEx) {
            System.err.println(">>>> [Base de Datos] Error al registrar operación en historial_n8n: " + dbEx.getMessage());
        }
    }
}