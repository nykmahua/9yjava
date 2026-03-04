/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.common.license;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class ActivationCodeUtil {

    private static final char[] ALPHABET = "abcdefghjkmnpqrstuvwxyz023456789".toCharArray();

    private static final int BASE = ALPHABET.length;

    private static final byte[] KEY = "vire@com".getBytes();

    public static void verify(String code, String serialNumber) throws Exception {
        String normalized = code.replace("-", "").toLowerCase();
        BigInteger value = decode(normalized);

        byte[] raw = toFixed(value, 3);

        byte machineFp = raw[0];
        byte[] tag = new byte[]{raw[1], raw[2]};

        byte[] mh = sha256(serialNumber.getBytes(StandardCharsets.UTF_8));
        int expectedFp = mh[0];

        if (machineFp != expectedFp)
            throw new IllegalArgumentException("machine mismatch");

        byte[] expectedTag = Arrays.copyOf(hmacSha256(KEY, new byte[]{machineFp}), 2);

        if (!Arrays.equals(tag, expectedTag))
            throw new IllegalArgumentException("invalid");
    }

    private static BigInteger decode(String str) {
        BigInteger result = BigInteger.ZERO;
        BigInteger base = BigInteger.valueOf(BASE);

        for (char c : str.toCharArray()) {
            int index = indexOf(c);
            if (index < 0)
                throw new IllegalArgumentException("bad char");
            result = result.multiply(base).add(BigInteger.valueOf(index));
        }

        return result;
    }

    private static int indexOf(char c) {
        for (int i = 0; i < ALPHABET.length; i++) {
            if (ALPHABET[i] == c) {
                return i;
            }
        }
        return -1;
    }

    private static byte[] toFixed(BigInteger bi, int len) {
        byte[] bytes = bi.toByteArray();
        byte[] result = new byte[len];
        System.arraycopy(bytes,
                Math.max(0, bytes.length - len),
                result,
                Math.max(0, len - bytes.length),
                Math.min(len, bytes.length));
        return result;
    }

    private static byte[] sha256(byte[] bytes) throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256").digest(bytes);
    }

    private static byte[] hmacSha256(byte[] key, byte[] msg) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(msg);
    }

}
