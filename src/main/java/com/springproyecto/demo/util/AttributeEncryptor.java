package com.springproyecto.demo.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Component;

@Converter
@Component // Crucial para que puedas usar @Autowired en UsuarioPersistence
public class AttributeEncryptor implements AttributeConverter<String, String> {

    private final TextEncryptor encryptor;

    // El constructor carga las llaves desde application.properties
    public AttributeEncryptor(@Value("${api.encrypt.password}") String password,
                              @Value("${api.encrypt.salt}") String salt) {
        // Inicializa el motor de encriptación de Spring Security
        this.encryptor = Encryptors.text(password, salt);
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        // Uso: Cuando vas a hacer un INSERT o UPDATE (Encriptar)
        if (attribute == null || attribute.isEmpty()) {
            return attribute;
        }
        try {
            return encryptor.encrypt(attribute);
        } catch (Exception e) {
            throw new RuntimeException("Error al encriptar el dato: " + e.getMessage());
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        // Uso: Cuando haces un SELECT y lees el ResultSet (Desencriptar)
        if (dbData == null || dbData.isEmpty()) {
            return dbData;
        }
        try {
            return encryptor.decrypt(dbData);
        } catch (Exception e) {
            // Si el dato en la DB no está encriptado, fallará aquí.
            // Esto es normal si tienes datos viejos "limpios".
            return dbData;
        }
    }
}