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

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.io.IOUtils;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Enumeration;

public class ScenarioCrypt {

    private static final byte[] MASTER_KEY = "783e8c4f3a5902c92db5f11d60b9631599e8e62b09b1254094eb6667e8a8c974".getBytes();

    public static void decryptArchive(String machineId, File file, OutputStream out) throws Exception {
        try (ZipFile zip = new ZipFile(file);
             ZipArchiveOutputStream zOut = new ZipArchiveOutputStream(out)) {
            Enumeration<ZipArchiveEntry> entries = zip.getEntries();

            ZipArchiveEntry idEntry = null;
            while (entries.hasMoreElements()) {
                ZipArchiveEntry entry = entries.nextElement();
                String entryName = entry.getName();
                if (entryName.contains("vire_scenario_id")) {
                    idEntry = entry;
                    break;
                }
            }
            boolean needDecrypt = idEntry != null;

            byte[] key = null;
            if (needDecrypt) {
                InputStream idInput = zip.getInputStream(idEntry);
                String scenarioIdStr = IOUtils.toString(idInput, StandardCharsets.UTF_8);
                long scenarioId = Long.parseLong(scenarioIdStr);
                key = deriveKey(scenarioId, machineId);
            }

            entries = zip.getEntries();
            while (entries.hasMoreElements()) {
                ZipArchiveEntry entry = entries.nextElement();
                needDecrypt = (!needDecrypt || idEntry != entry) && !exclude(entry.getName());

                ZipArchiveEntry newEntry = new ZipArchiveEntry(entry.getName());
                zOut.putArchiveEntry(newEntry);
                try (InputStream input = zip.getInputStream(entry)) {
                    if (needDecrypt) {
                        byte[] data = IOUtils.toByteArray(input);
                        byte[] decryptedData = decrypt(data, key);
                        zOut.write(decryptedData);
                    } else {
                        IOUtils.copy(input, zOut);
                    }
                }
                zOut.closeArchiveEntry();
            }
        }
    }

    private static byte[] decrypt(byte[] data, byte[] key) throws Exception {
        byte[] iv = Arrays.copyOfRange(data, 0, 12);
        byte[] cipherText = Arrays.copyOfRange(data, 12, data.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");

        cipher.init(Cipher.DECRYPT_MODE, keySpec, spec);

        return cipher.doFinal(cipherText);
    }

    private static byte[] deriveKey(long scenarioId, String machineId) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(MASTER_KEY, "HmacSHA256"));

        mac.update(ByteBuffer.allocate(8).putLong(scenarioId).array());
        mac.update(machineId.getBytes(StandardCharsets.UTF_8));

        byte[] full = mac.doFinal();

        return Arrays.copyOf(full, 32);
    }

    private static boolean exclude(String entryName) {
        return entryName.equals("doc")
                || entryName.startsWith("doc/")
                || entryName.contains("/doc/");
    }

}
