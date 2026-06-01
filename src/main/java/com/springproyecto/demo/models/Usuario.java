package com.springproyecto.demo.models;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

public class Usuario {

    private Long id; // Mapea con 'id_usuario' de la base de datos
    private String nombre;
    private String apellido;
    private String correo;
    private String contrasena;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date fecha_nacimiento;

    private String barrio;
    private String rol;
    private String estado;
    private Date fecha_registro;
    private Date last_update;
    private String foto;
    private String reset_token;

    // Constructor vacío obligatorio para Thymeleaf
    public Usuario() {}

    // --- GETTERS Y SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public Date getFecha_nacimiento() { return fecha_nacimiento; }
    public void setFecha_nacimiento(Date fecha_nacimiento) { this.fecha_nacimiento = fecha_nacimiento; }

    public String getBarrio() { return barrio; }
    public void setBarrio(String barrio) { this.barrio = barrio; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Date getFecha_registro() { return fecha_registro; }
    public void setFecha_registro(Date fecha_registro) { this.fecha_registro = fecha_registro; }

    public Date getLast_update() { return last_update; }
    public void setLast_update(Date last_update) { this.last_update = last_update; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }

    public String getReset_token() { return reset_token; }
    public void setReset_token(String reset_token) { this.reset_token = reset_token; }
}