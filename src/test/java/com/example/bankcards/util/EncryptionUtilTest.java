package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilTest {

    private static final byte[] KEY = new byte[32];
    static {
        for (int i = 0; i < 32; i++) {
            KEY[i] = (byte) i;
        }
    }

    @Test
    void encryptDecrypt_roundtrip() {
        EncryptionUtil util = new EncryptionUtil(KEY);
        String plain = "1234567812345678";
        String encrypted = util.encrypt(plain);
        assertNotEquals(plain, encrypted);
        assertEquals(plain, util.decrypt(encrypted));
    }

    @Test
    void encrypt_producesDifferentCiphertext() {
        EncryptionUtil util = new EncryptionUtil(KEY);
        String plain = "1234567812345678";
        String enc1 = util.encrypt(plain);
        String enc2 = util.encrypt(plain);
        assertNotEquals(enc1, enc2);
        assertEquals(plain, util.decrypt(enc1));
        assertEquals(plain, util.decrypt(enc2));
    }

    @Test
    void decrypt_invalid_throws() {
        EncryptionUtil util = new EncryptionUtil(KEY);
        assertThrows(Exception.class, () -> util.decrypt("invalid-base64!!!"));
    }
}
