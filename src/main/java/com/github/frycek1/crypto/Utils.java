package com.github.frycek1.crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class Utils {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH_BIT = 128;
    private static final int IV_LENGTH_BYTE = 12;

    public record EncryptedSecret(String cipherText, String iv) {}


    private static SecretKeySpec deriveKey(String masterPassword) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = digest.digest(masterPassword.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static EncryptedSecret encrypt(String plainText, String masterPassword) throws Exception {
        SecretKeySpec key = deriveKey(masterPassword);

        byte[] iv = new byte[IV_LENGTH_BYTE];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec gcmParamSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, gcmParamSpec);

        byte[] cipherTextBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        String encodedCipherText = Base64.getEncoder().encodeToString(cipherTextBytes);
        String encodedIv = Base64.getEncoder().encodeToString(iv);

        return new EncryptedSecret(encodedCipherText, encodedIv);
    }

    public static String decrypt(String cipherTextBase64, String ivBase64, String masterPassword) throws Exception {
        SecretKeySpec key = deriveKey(masterPassword);

        byte[] cipherTextBytes = Base64.getDecoder().decode(cipherTextBase64);
        byte[] iv = Base64.getDecoder().decode(ivBase64);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec gcmParamSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, gcmParamSpec);

        byte[] plainTextBytes = cipher.doFinal(cipherTextBytes);
        return new String(plainTextBytes, StandardCharsets.UTF_8);
    }
}
