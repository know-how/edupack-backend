package com.edupack.encryption;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface EncryptionService {

    String encrypt(String rawText);

    String decrypt(String encryptedString);

}
