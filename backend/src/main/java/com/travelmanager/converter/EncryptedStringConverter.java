package com.travelmanager.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * JPA AttributeConverter for transparently encrypting and decrypting String fields.
 * Data is encrypted before being stored in the database and decrypted when retrieved.
 */
@Converter
@Component
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    private static StringEncryptor encryptor;

    /**
     * Sets the encryptor statically to be used by all instances.
     * This is necessary because JPA creates converter instances independently.
     */
    @Autowired
    public void setEncryptor(StringEncryptor jasyptStringEncryptor) {
        EncryptedStringConverter.encryptor = jasyptStringEncryptor;
    }

    /**
     * Converts the entity attribute to database column value (encryption).
     * 
     * @param attribute The plain text value from the entity
     * @return Encrypted value to store in database, or null if attribute is null
     */
    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return attribute;
        }
        
        if (encryptor == null) {
            throw new IllegalStateException("StringEncryptor not initialized. Ensure EncryptionConfig is loaded.");
        }
        
        return encryptor.encrypt(attribute);
    }

    /**
     * Converts the database column value to entity attribute (decryption).
     * 
     * @param dbData The encrypted value from the database
     * @return Decrypted plain text value, or null if dbData is null
     */
    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return dbData;
        }
        
        if (encryptor == null) {
            throw new IllegalStateException("StringEncryptor not initialized. Ensure EncryptionConfig is loaded.");
        }
        
        try {
            return encryptor.decrypt(dbData);
        } catch (Exception e) {
            // If decryption fails, it might be an unencrypted legacy value
            // In production, you should handle this appropriately
            throw new IllegalStateException("Failed to decrypt data. Ensure encryption key is correct.", e);
        }
    }
}
