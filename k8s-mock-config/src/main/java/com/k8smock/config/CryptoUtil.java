package com.k8smock.config;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * 简单AES加密工具 — 用于配置文件密码加密
 * 密钥默认: K8sMock@2026#Key (16字节/AES-128)
 */
public class CryptoUtil {
    private static final String DEFAULT_KEY = "K8sMock@2026#Key";

    public static String encrypt(String plainText) {
        return encrypt(plainText, DEFAULT_KEY);
    }

    public static String decrypt(String cipherText) {
        return decrypt(cipherText, DEFAULT_KEY);
    }

    public static String encrypt(String plainText, String key) {
        try {
            SecretKeySpec skey = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, skey);
            return Base64.getEncoder().encodeToString(cipher.doFinal(plainText.getBytes("UTF-8")));
        } catch (Exception e) {
            throw new RuntimeException("Encrypt failed", e);
        }
    }

    public static String decrypt(String cipherText, String key) {
        try {
            SecretKeySpec skey = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, skey);
            return new String(cipher.doFinal(Base64.getDecoder().decode(cipherText)), "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("Decrypt failed", e);
        }
    }

    /** 智能解密：cipherText以ENC(开头则解密，否则原样返回 */
    public static String decryptIfNeeded(String value) {
        if (value == null) return null;
        if (value.startsWith("ENC(") && value.endsWith(")")) {
            return decrypt(value.substring(4, value.length() - 1));
        }
        return value;
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            System.out.println("ENC(" + encrypt(args[0]) + ")");
        }
    }
}
