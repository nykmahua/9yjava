package com.vire.code.scenario.module.utils;

import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.CipherMode;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import org.bouncycastle.jcajce.io.CipherInputStream;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import java.io.InputStream;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/2 11:56
 */
public class EncryptUtil {

    private static final String key = "3496f153d36778e475ef8eb87d827c75f5dcfadb1b22c0bb4f73a95bcad42630";

    public static InputStream encryptInputStreamWithAes(InputStream inputStream) {
        AES aes = SecureUtil.aes(HexUtil.decodeHex(key));
        Cipher cipher = aes.setMode(CipherMode.encrypt).getCipher();
        return new CipherInputStream(inputStream, cipher);
    }

    public static InputStream decryptInputStreamWithAes(InputStream inputStream) {
        AES aes = SecureUtil.aes(HexUtil.decodeHex(key));
        Cipher cipher = aes.setMode(CipherMode.decrypt).getCipher();
        return new CipherInputStream(inputStream, cipher);
    }

    public static void main(String[] args) {
        // 生成一个符合AES规范的KEY
        SecretKey key = SecureUtil.generateKey("AES", 256);
        byte[] encoded = key.getEncoded();
        System.out.println(HexUtil.encodeHexStr(encoded));
    }
}
