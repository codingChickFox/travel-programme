package com.travelmanager.config;

import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for data encryption using Jasypt.
 * Provides AES-256 encryption for sensitive personal data.
 */
@Configuration
public class EncryptionConfig {

    @Value("${encryption.secret.key:defaultSecretKeyChangeInProduction}")
    private String encryptionKey;

    /**
     * Creates a StringEncryptor bean for encrypting/decrypting sensitive data.
     * Uses AES-256 encryption algorithm for maximum security.
     * 
     * @return Configured StringEncryptor instance
     */
    @Bean(name = "jasyptStringEncryptor")
    public StringEncryptor stringEncryptor() {
        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        
        // Use the encryption key from environment variable or default
        config.setPassword(encryptionKey);
        
        // Use strong encryption algorithm
        config.setAlgorithm("PBEWithHMACSHA512AndAES_256");
        
        // Number of iterations for key derivation (higher is more secure but slower)
        config.setKeyObtentionIterations("1000");
        
        // Pool size for better performance
        config.setPoolSize("1");
        
        // Provider for encryption
        config.setProviderName("SunJCE");
        
        // Salt generator
        config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
        
        // IV generator for AES
        config.setIvGeneratorClassName("org.jasypt.iv.RandomIvGenerator");
        
        // Output type
        config.setStringOutputType("base64");
        
        encryptor.setConfig(config);
        return encryptor;
    }
}
