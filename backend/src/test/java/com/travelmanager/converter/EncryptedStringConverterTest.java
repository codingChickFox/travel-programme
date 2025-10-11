package com.travelmanager.converter;

import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for EncryptedStringConverter to ensure proper encryption and decryption
 */
class EncryptedStringConverterTest {

    private StringEncryptor jasyptStringEncryptor;
    private EncryptedStringConverter converter;

    @BeforeEach
    void setUp() {
        // Create a test encryptor with the same configuration as production
        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        
        config.setPassword("testSecretKey");
        config.setAlgorithm("PBEWithHMACSHA512AndAES_256");
        config.setKeyObtentionIterations("1000");
        config.setPoolSize("1");
        config.setProviderName("SunJCE");
        config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
        config.setIvGeneratorClassName("org.jasypt.iv.RandomIvGenerator");
        config.setStringOutputType("base64");
        
        encryptor.setConfig(config);
        jasyptStringEncryptor = encryptor;
        
        converter = new EncryptedStringConverter();
        converter.setEncryptor(jasyptStringEncryptor);
    }

    @Test
    void testEncryptDecrypt_Email() {
        String originalEmail = "test@example.com";
        
        // Encrypt
        String encrypted = converter.convertToDatabaseColumn(originalEmail);
        
        // Verify it's encrypted (not the same as original)
        assertNotEquals(originalEmail, encrypted);
        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());
        
        // Decrypt
        String decrypted = converter.convertToEntityAttribute(encrypted);
        
        // Verify decrypted matches original
        assertEquals(originalEmail, decrypted);
    }

    @Test
    void testEncryptDecrypt_PhoneNumber() {
        String originalPhone = "+1-555-123-4567";
        
        // Encrypt
        String encrypted = converter.convertToDatabaseColumn(originalPhone);
        
        // Verify it's encrypted
        assertNotEquals(originalPhone, encrypted);
        
        // Decrypt
        String decrypted = converter.convertToEntityAttribute(encrypted);
        
        // Verify decrypted matches original
        assertEquals(originalPhone, decrypted);
    }

    @Test
    void testEncryptDecrypt_PassportNumber() {
        String originalPassport = "AB1234567";
        
        // Encrypt
        String encrypted = converter.convertToDatabaseColumn(originalPassport);
        
        // Verify it's encrypted
        assertNotEquals(originalPassport, encrypted);
        
        // Decrypt
        String decrypted = converter.convertToEntityAttribute(encrypted);
        
        // Verify decrypted matches original
        assertEquals(originalPassport, decrypted);
    }

    @Test
    void testNullValue() {
        // Encrypt null
        String encrypted = converter.convertToDatabaseColumn(null);
        assertNull(encrypted);
        
        // Decrypt null
        String decrypted = converter.convertToEntityAttribute(null);
        assertNull(decrypted);
    }

    @Test
    void testEmptyString() {
        String empty = "";
        
        // Encrypt empty string
        String encrypted = converter.convertToDatabaseColumn(empty);
        assertEquals(empty, encrypted);
        
        // Decrypt empty string
        String decrypted = converter.convertToEntityAttribute(empty);
        assertEquals(empty, decrypted);
    }

    @Test
    void testMultipleEncryptions_ProduceDifferentValues() {
        String original = "test@example.com";
        
        // Encrypt the same value multiple times
        String encrypted1 = converter.convertToDatabaseColumn(original);
        String encrypted2 = converter.convertToDatabaseColumn(original);
        
        // Due to random salt/IV, encrypted values should be different
        assertNotEquals(encrypted1, encrypted2);
        
        // But both should decrypt to the same original value
        assertEquals(original, converter.convertToEntityAttribute(encrypted1));
        assertEquals(original, converter.convertToEntityAttribute(encrypted2));
    }

    @Test
    void testSpecialCharacters() {
        String originalWithSpecialChars = "test+special@example.com!#$%";
        
        // Encrypt
        String encrypted = converter.convertToDatabaseColumn(originalWithSpecialChars);
        
        // Verify it's encrypted
        assertNotEquals(originalWithSpecialChars, encrypted);
        
        // Decrypt
        String decrypted = converter.convertToEntityAttribute(encrypted);
        
        // Verify decrypted matches original
        assertEquals(originalWithSpecialChars, decrypted);
    }
}
