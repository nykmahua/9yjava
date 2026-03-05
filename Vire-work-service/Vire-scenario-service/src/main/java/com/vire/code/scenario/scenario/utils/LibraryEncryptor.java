package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.CipherMode;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Slf4j
@Component
public class LibraryEncryptor {

    @Value(value = "${model-library.export.key}")
    private String modelLibraryExportKey;

    private static final String DEFAULT_KEY = "edb12514de709e665026ac6c5d2124e2a8cce2742a72579df6d97787cc06237d";

    public static final String ENCRYPTED_FLAG_FILE = "VIRE_ENCRYPTED";


    public void encryptLibrary(byte[] zipData, OutputStream os) {
        try {
            encryptFiles(zipData, modelLibraryExportKey, os);
        } catch (IOException e) {
            throw new ServiceException("加密模型库失败");
        }
    }

    private void decryptLibrary(byte[] zipData, InputStream is, OutputStream os) {
        try {
            decryptFiles(zipData, modelLibraryExportKey, os);
        } catch (IOException e) {
            throw new ServiceException("解密模型库失败");
        }
    }

    public static void encryptFiles(byte[] data, String key, OutputStream os) throws IOException {
        copyZip(new ByteArrayInputStream(data), os, fileData -> encrypt(fileData, key));
    }

    public static void decryptFiles(byte[] data, String key, OutputStream os) throws IOException {
        copyZip(new ByteArrayInputStream(data), os, fileData -> decrypt(fileData, key));
    }

    public byte[] decryptFile(byte[] file) {
        return decrypt(file, modelLibraryExportKey);
    }

    public byte[] decryptFile(InputStream is) throws IOException {
        byte[] data = IOUtils.toByteArray(is);
        return decrypt(data, modelLibraryExportKey);
    }

    public byte[] encryptFile(byte[] file) {
        return encrypt(file, modelLibraryExportKey);
    }

    private static void copyZip(InputStream in, OutputStream os, Function<byte[], byte[]> dataHandler) throws IOException {
        try (ZipInputStream zIn = new ZipInputStream(in);
             ZipOutputStream zipOut = new ZipOutputStream(os)) {
            ZipEntry entry;
            while ((entry = zIn.getNextEntry()) != null) {
                ZipEntry newEntry = new ZipEntry(entry.getName());
                zipOut.putNextEntry(newEntry);
                if (!entry.isDirectory()) {
                    byte[] fileData = IOUtils.toByteArray(zIn);
                    fileData = dataHandler.apply(fileData);
                    zipOut.write(fileData);
                }
                zipOut.closeEntry();
                zIn.closeEntry();
            }
        }
    }


    public static byte[] encrypt(byte[] data, String key) {
        if (StringUtils.isBlank(key)) {
            key = DEFAULT_KEY;
        }

        byte[] encryptedData;
        try {
            AES aes = SecureUtil.aes(HexUtil.decodeHex(key));
            Cipher cipher = aes.setMode(CipherMode.encrypt).getCipher();
            encryptedData = cipher.doFinal(data);
        } catch (Exception e) {
            log.error("加密失败", e);
            throw new ServiceException("加密失败");
        }

        return ArrayUtils.addAll(ENCRYPTED_FLAG_FILE.getBytes(StandardCharsets.UTF_8), encryptedData);
    }

    public static byte[] decrypt(byte[] data, String key) {
        if (data == null || data.length == 0 || data.length < ENCRYPTED_FLAG_FILE.length()) {
            return data;
        }

        if (StringUtils.isBlank(key)) {
            key = DEFAULT_KEY;
        }

        int encryptEndFlagIndex = 0;
        for (int i = 0; i < ENCRYPTED_FLAG_FILE.length(); i++) {
            if (ENCRYPTED_FLAG_FILE.charAt(i) != data[i]) {
                break;
            }
            encryptEndFlagIndex = i;
        }

        // 未找到加密标志位，直接返回
        if (encryptEndFlagIndex != ENCRYPTED_FLAG_FILE.length() - 1) {
            return data;
        }

        byte[] encryptedData = ArrayUtils.subarray(data, encryptEndFlagIndex + 1, data.length);
        byte[] decryptedData;
        try {
            AES aes = SecureUtil.aes(HexUtil.decodeHex(key));
            Cipher cipher = aes.setMode(CipherMode.decrypt).getCipher();
            decryptedData = cipher.doFinal(encryptedData);
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new ServiceException("解密失败");
        }

        return decryptedData;
    }

}
