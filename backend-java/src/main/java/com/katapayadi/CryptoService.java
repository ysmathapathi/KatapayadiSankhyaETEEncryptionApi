package com.katapayadi;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

public class CryptoService {
    private static final int KEY_LENGTH = 256;
    private static final int IV_LENGTH = 12;
    private static final int SALT_LENGTH = 16;
    private static final int TAG_LENGTH = 128;

    public static class EncryptionResult {
        public final String phrase;
        public final String hash;

        public EncryptionResult(String phrase, String hash) {
            this.phrase = phrase;
            this.hash = hash;
        }
    }

    public static EncryptionResult encryptText(String plaintext, String password) throws Exception {
        byte[] salt = generateRandomBytes(SALT_LENGTH);
        byte[] iv = generateRandomBytes(IV_LENGTH);
        SecretKey key = deriveKey(password.toCharArray(), salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes("UTF-8"));

        byte[] bundle = concat(salt, iv, ciphertext);
        String decimal = bytesToDecimal(bundle);
        String phrase = KatapayadiUtils.digitsToSanskrit(decimal);
        String hash = computeSha256(bundle);

        return new EncryptionResult(phrase, hash);
    }

    public static String decryptText(String phrase, String password) throws Exception {
        String decimal = KatapayadiUtils.sanskritToDigits(phrase);
        byte[] bundle = decimalToBytes(decimal);
        byte[] salt = slice(bundle, 0, SALT_LENGTH);
        byte[] iv = slice(bundle, SALT_LENGTH, SALT_LENGTH + IV_LENGTH);
        byte[] ciphertext = slice(bundle, SALT_LENGTH + IV_LENGTH, bundle.length);
        SecretKey key = deriveKey(password.toCharArray(), salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] plaintext = cipher.doFinal(ciphertext);
        return new String(plaintext, "UTF-8");
    }

    private static byte[] generateRandomBytes(int length) {
        byte[] data = new byte[length];
        new SecureRandom().nextBytes(data);
        return data;
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 150000, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
    }

    private static byte[] concat(byte[] a, byte[] b, byte[] c) {
        byte[] result = new byte[a.length + b.length + c.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        System.arraycopy(c, 0, result, a.length + b.length, c.length);
        return result;
    }

    private static byte[] slice(byte[] array, int start, int end) {
        byte[] slice = new byte[end - start];
        System.arraycopy(array, start, slice, 0, slice.length);
        return slice;
    }

    private static String bytesToDecimal(byte[] bytes) {
        java.math.BigInteger value = new java.math.BigInteger(1, bytes);
        return value.toString(10);
    }

    private static byte[] decimalToBytes(String decimal) {
        java.math.BigInteger value = new java.math.BigInteger(decimal, 10);
        byte[] bytes = value.toByteArray();
        if (bytes[0] == 0) {
            byte[] trimmed = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, trimmed, 0, trimmed.length);
            return trimmed;
        }
        return bytes;
    }

    private static String computeSha256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return bytesToHex(digest.digest(data));
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }
}
