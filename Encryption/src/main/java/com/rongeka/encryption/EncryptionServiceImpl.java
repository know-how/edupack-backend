package com.edupack.encryption;

import org.springframework.stereotype.Component;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Component
class EncryptionServiceImpl implements EncryptionService {

    @Override
    public String encrypt(String rawText) {
        return TextEncrypterAndDecrypterAttributeConverter.encrypt(rawText);
    }

    @Override
    public String decrypt(String encryptedString) {
        return TextEncrypterAndDecrypterAttributeConverter.decrypt(encryptedString);
    }
}
