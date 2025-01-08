package com.edupack.encryption;

import lombok.extern.slf4j.Slf4j;
import oracle.security.pki.Cipher;
import oracle.security.pki.IvParameterSpec;
import oracle.security.pki.NoSuchPaddingException;
//import jakarta.crypto.Cipher;
//import jakarta.crypto.NoSuchPaddingException;
//import jakarta.crypto.spec.IvParameterSpec;
//import jakarta.crypto.spec.SecretKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import static java.util.Objects.nonNull;

@Slf4j
class CipherFactory {

    private static final String PASS_KEY = "3MAz7Bp*%IK5Px0T";
    private static final String INIT_VECTOR = "2!W5^DM&$@Ho7c9e";
    private static final String ALGORITHM = "AES/CBC/PKCS5PADDING";

    private static Cipher encryptingCipher;
    private static Cipher decryptingCipher;

    private CipherFactory() {}

    static Cipher getEncryptingCipherDefaultInstance() {
        if (nonNull(encryptingCipher)) {
            return encryptingCipher;
        } else {
            try {
                IvParameterSpec iv = new IvParameterSpec(INIT_VECTOR.getBytes(StandardCharsets.UTF_8));
                SecretKeySpec skeySpec = new SecretKeySpec(PASS_KEY.getBytes(StandardCharsets.UTF_8), "AES");

                encryptingCipher = Cipher.getInstance(ALGORITHM);
                encryptingCipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
            } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException
                     | InvalidAlgorithmParameterException ex) {
                log.error("Failed to instantiate cipher due to: {}", ex.getMessage());
                log.error("{}", (Object) ex.getStackTrace());
            }
            return encryptingCipher;
        }
    }

    static Cipher getDecryptingCipherDefaultInstance() {
        if (nonNull(decryptingCipher)) {
            return decryptingCipher;
        } else {
            try {
                IvParameterSpec iv = new IvParameterSpec(INIT_VECTOR.getBytes(StandardCharsets.UTF_8));
                SecretKeySpec skeySpec = new SecretKeySpec(PASS_KEY.getBytes(StandardCharsets.UTF_8), "AES");

                decryptingCipher = Cipher.getInstance(ALGORITHM);
                decryptingCipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
            } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException
                     | InvalidAlgorithmParameterException ex) {
                log.error("Failed to instantiate cipher due to: {}", ex.getMessage());
                log.error("{}", (Object) ex.getStackTrace());
            }
            return decryptingCipher;
        }
    }
}
