package com.vire.code.task.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class ErrorFingerprintGenerator {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private ErrorFingerprintGenerator() {
    }

    public static String generate(String serviceName, String errorCode, String exceptionType, String title) {
        String source = value(serviceName) + '|' + value(errorCode) + '|' + value(exceptionType) + '|' + value(title);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            char[] result = new char[digest.length * 2];
            for (int i = 0; i < digest.length; i++) {
                int value = digest[i] & 0xff;
                result[i * 2] = HEX[value >>> 4];
                result[i * 2 + 1] = HEX[value & 0x0f];
            }
            return new String(result);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前运行环境不支持SHA-256", e);
        }
    }

    private static String value(String value) {
        return value == null ? "" : value.trim();
    }
}
