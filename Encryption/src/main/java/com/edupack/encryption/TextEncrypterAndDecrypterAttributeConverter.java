package com.edupack.encryption;

import lombok.extern.slf4j.Slf4j;
import lombok.val;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.io.Serializable;
import java.util.Base64;

@Slf4j
@Converter
public class TextEncrypterAndDecrypterAttributeConverter implements AttributeConverter<String, String>, Serializable {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return decrypt(dbData);
    }

    static String encrypt(String attribute) {
        val encryptingCipher = CipherFactory.getEncryptingCipherDefaultInstance();
        String encryptedText = null;
        try {
            val encryptedByte = encryptingCipher.doFinal(attribute.getBytes());
            encryptedText = Base64.getEncoder().encodeToString(encryptedByte);
        } catch (Exception e) {
            log.error("Failed to encrypt due to : {}", e.getMessage());
        }
        return encryptedText;
    }

    static String decrypt(String dbData) {
        val decryptingCipher = CipherFactory.getDecryptingCipherDefaultInstance();
        String decryptedText = null;
        try {
            val encryptedByte = decryptingCipher.doFinal(Base64.getDecoder().decode(dbData));
            decryptedText = new String(encryptedByte);
        } catch (Exception e) {
            log.error("Failed to decrypt due to : {}", e.getMessage());
        }
        return decryptedText;
    }

}
