package com.springproyecto.demo.conexion;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Component
public class Conexion {

    private static final Logger logger = LogManager.getLogger(Conexion.class);

    // Inyectamos los valores directamente desde el application.properties
    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String user;

    @Value("${spring.datasource.password}")
    private String pass;

    @Value("${spring.datasource.driver-class-name}")
    private String driver;

    public Connection getConexion() throws SQLException, ClassNotFoundException {
        try {
            // Registra el driver dinámicamente usando la propiedad
            Class.forName(driver);
            logger.info("Conectando a la base de datos en: " + url);
            return DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException e) {
            logger.error("No se encontró el driver de la base de datos: " + driver, e);
            throw e;
        } catch (SQLException e) {
            logger.error("Error al establecer la conexión con MySQL. Verifica si el servicio está activo.", e);
            throw e;
        }
    }
}