package com.springproyecto.demo.persistence;

import com.springproyecto.demo.conexion.Conexion;
import com.springproyecto.demo.models.Usuario;
import com.springproyecto.demo.util.AttributeEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // Importante
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UsuarioPersistence {

    @Autowired
    private Conexion db;

    @Autowired
    private AttributeEncryptor encryptor;

    // 🔐 Inyectamos el encriptador oficial de Spring Security
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> findAll() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";

        try (Connection con = db.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getLong("id_usuario"));
                u.setNombre(rs.getString("nombre")); // Texto plano
                u.setApellido(rs.getString("apellido")); // Texto plano

                // DESENCRIPTAR CORREO (Doble vía)
                String correoCifrado = rs.getString("correo");
                u.setCorreo(correoCifrado != null ? encryptor.convertToEntityAttribute(correoCifrado) : "");

                // NOTA: La contraseña NO se desencripta en el listado por seguridad (BCrypt es una sola vía)
                u.setContrasena(rs.getString("contrasena"));

                u.setBarrio(rs.getString("barrio")); // Texto plano
                u.setRol(rs.getString("rol")); // Texto plano
                u.setEstado(rs.getString("estado")); // Texto plano
                lista.add(u);
            }
        }
        return lista;
    }

    public void save(Usuario user) throws Exception {
        String sql = "INSERT INTO usuarios (nombre, apellido, correo, contrasena, fecha_nacimiento, barrio, rol, estado) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = db.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getNombre());
            ps.setString(2, user.getApellido());

            // 1. Ciframos el correo con tu AttributeEncryptor (Simétrico)
            ps.setString(3, encryptor.convertToDatabaseColumn(user.getCorreo()));

            // 2. Encriptamos la contraseña con Spring Security BCrypt (Asimétrico/Hash)
            String claveHasheada = passwordEncoder.encode(user.getContrasena());
            ps.setString(4, claveHasheada);

            if (user.getFecha_nacimiento() != null) {
                ps.setDate(5, new java.sql.Date(user.getFecha_nacimiento().getTime()));
            } else {
                ps.setDate(5, null);
            }

            ps.setString(6, user.getBarrio());
            ps.setString(7, user.getRol());
            ps.setString(8, user.getEstado());
            ps.executeUpdate();
        }
    }

    public void update(Usuario user) throws Exception {
        // Si el usuario cambia la contraseña en el formulario, la actualizamos encriptada.
        // Si viene vacía, conservamos la que ya tenía para no dañarla.
        boolean actualizaClave = user.getContrasena() != null && !user.getContrasena().trim().isEmpty();

        String sql;
        if (actualizaClave) {
            sql = "UPDATE usuarios SET nombre=?, apellido=?, correo=?, contrasena=?, barrio=?, rol=?, estado=? WHERE id_usuario=?";
        } else {
            sql = "UPDATE usuarios SET nombre=?, apellido=?, correo=?, barrio=?, rol=?, estado=? WHERE id_usuario=?";
        }

        try (Connection con = db.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getNombre());
            ps.setString(2, user.getApellido());
            ps.setString(3, encryptor.convertToDatabaseColumn(user.getCorreo()));

            if (actualizaClave) {
                ps.setString(4, passwordEncoder.encode(user.getContrasena())); // Encripta nueva clave
                ps.setString(5, user.getBarrio());
                ps.setString(6, user.getRol());
                ps.setString(7, user.getEstado());
                ps.setLong(8, user.getId());
            } else {
                ps.setString(4, user.getBarrio());
                ps.setString(5, user.getRol());
                ps.setString(6, user.getEstado());
                ps.setLong(7, user.getId());
            }

            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws Exception {
        String sqlAuditoria = "DELETE FROM auditoria WHERE id_usuario = ?";
        String sqlUsuario = "DELETE FROM usuarios WHERE id_usuario = ?";

        try (Connection con = db.getConexion()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = con.prepareStatement(sqlAuditoria)) {
                    ps1.setLong(1, id);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = con.prepareStatement(sqlUsuario)) {
                    ps2.setLong(1, id);
                    ps2.executeUpdate();
                }
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<Usuario> buscarPorId(Long id) throws Exception {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";
        try (Connection con = db.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getLong("id_usuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setApellido(rs.getString("apellido"));

                    String correoCifrado = rs.getString("correo");
                    u.setCorreo(correoCifrado != null ? encryptor.convertToEntityAttribute(correoCifrado) : "");

                    u.setContrasena(rs.getString("contrasena"));
                    u.setBarrio(rs.getString("barrio"));
                    u.setRol(rs.getString("rol"));
                    u.setEstado(rs.getString("estado"));
                    lista.add(u);
                }
            }
        }
        return lista;
    }

    public void guardarHistorialN8N(Long idUsuario, String accion, String estadoApi, String respuestaN8n) throws Exception {
        String sql = "INSERT INTO historial_n8n (id_usuario, accion, estado_api, respuesta_n8n) VALUES (?, ?, ?, ?)";

        try (Connection con = db.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (idUsuario != null) {
                ps.setLong(1, idUsuario);
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }
            ps.setString(2, accion);
            ps.setString(3, estadoApi);
            ps.setString(4, respuestaN8n);

            ps.executeUpdate();
        }
    }
}