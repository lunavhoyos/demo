package com.springproyecto.demo.controller;

import com.springproyecto.demo.models.Usuario;
import com.springproyecto.demo.persistence.UsuarioPersistence;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired; // Añadido
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class NuevoController {

    // CORREGIDO: Dejamos que Spring inyecte el componente correctamente
    @Autowired
    private UsuarioPersistence persistence;

    @GetMapping("/formulario")
    public String mostrarFormulario(
            @RequestParam(name = "id_usuario", required = false) Integer id,
            Model model) throws Exception {

        List<Usuario> listaUsuarios;

        if (id != null) {
            listaUsuarios = persistence.buscarPorId(Long.valueOf(id));
            if (!listaUsuarios.isEmpty()) {
                model.addAttribute("usuario", listaUsuarios.get(0));
            } else {
                model.addAttribute("usuario", new Usuario());
            }
        } else {
            listaUsuarios = persistence.findAll();
            model.addAttribute("usuario", new Usuario());
        }

        model.addAttribute("usuarios", listaUsuarios);

        // CORREGIDO: Retornamos el nombre de la plantilla HTML, NO un redirect,
        // para evitar bucles infinitos en el navegador.
        return "formulario_usuario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute("usuario") Usuario usuario) {
        try {
            // Protección contra valores nulos en el ID antes de comparar
            if (usuario.getId() != null && usuario.getId() > 0) {
                persistence.update(usuario);
            } else {
                persistence.save(usuario);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/usuarios/formulario";
    }

    // Cambia únicamente el método @PostMapping("/actualizar") dentro de tu NuevoController por este:

    @PostMapping("/actualizar")
    public String actualizarUsuario(@ModelAttribute("usuario") Usuario usuario) {
        try {
            if (usuario.getId() != null && usuario.getId() > 0) {
                // Si el campo de contraseña viene vacío desde la vista al editar,
                // recuperamos la contraseña actual de la BD para no borrarla ni dañarla
                if (usuario.getContrasena() == null || usuario.getContrasena().trim().isEmpty()) {
                    List<Usuario> existente = persistence.buscarPorId(usuario.getId());
                    if (!existente.isEmpty()) {
                        usuario.setContrasena(existente.get(0).getContrasena());
                    }
                }
                persistence.update(usuario);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/usuarios/formulario";
    }

    @GetMapping("/eliminar")
    public String eliminarUsuario(@RequestParam("id_usuario") int id) {
        try {
            System.out.println(">>>> EJECUTANDO ELIMINAR PARA EL ID: " + id);
            persistence.delete((long) id);
        } catch (Exception e) {
            System.out.println(">>>> ERROR AL ELIMINAR: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/usuarios/formulario";
    }

    @ControllerAdvice
    public class GlobalExceptionHandler {
        @ExceptionHandler(Exception.class)
        public String handleError500(Exception ex, Model model, HttpServletRequest request) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("url", request.getRequestURL());
            return "error/500";
        }

        @ExceptionHandler(NoHandlerFoundException.class)
        public String handleError404(NoHandlerFoundException ex, Model model) {
            model.addAttribute("url", ex.getRequestURL());
            return "error/404";
        }
    }
}