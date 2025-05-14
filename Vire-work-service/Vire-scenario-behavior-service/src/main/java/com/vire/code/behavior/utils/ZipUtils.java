package com.vire.code.behavior.utils;


import cn.hutool.core.io.FileUtil;
import com.vire.code.exception.ServiceException;
import lombok.SneakyThrows;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.FileHeader;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionLevel;
import net.lingala.zip4j.model.enums.CompressionMethod;
import net.lingala.zip4j.model.enums.EncryptionMethod;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * 解压缩
 */
public class ZipUtils {


    private static final String password = "1";

    /**
     * 加密压缩
     */
    @SneakyThrows
    public static void encryptFile(List<File> fileList, String zipFilePath, String password) throws ZipException {
        int fileLength = fileList.size();
        if (fileLength == 0) return;

        ZipParameters parameters = new ZipParameters();
        // 压缩方式
        parameters.setCompressionMethod(CompressionMethod.DEFLATE);
        // 压缩级别
        parameters.setCompressionLevel(CompressionLevel.NORMAL);
        parameters.setEncryptFiles(true);
        if (StringUtils.isNotBlank(password)){
            parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);
            ZipFile zipFile = new ZipFile(zipFilePath);
            zipFile.setPassword(password.toCharArray());
            zipFile.setCharset(Charset.forName("UTF-8"));

            for (File file : fileList) {
                zipFile.addFolder(file, parameters);
            }

        }

    }

    public static void encryptFile(List<File> fileList, String zipFilePath) throws ZipException {
        encryptFile(fileList, zipFilePath, password);
    }

    /**
     * 解密
     */
    @SneakyThrows
    public static List<File> deCompress(File zipFile, String dest, String password) throws ZipException {
        File destDir = FileUtil.newFile(dest);
        if (!FileUtil.isDirectory(destDir)) return null;


        if (FileUtil.exist(destDir)){
            FileUtil.mkdir(destDir);
        }

        // 初始化zip工具
        ZipFile zFile = new ZipFile(zipFile);
        zFile.setCharset(Charset.forName("UTF-8"));
        if (!zFile.isValidZipFile()) throw new ServiceException("压缩文件不合法，可能被损坏。");

        // 判断是否加密
        if (zFile.isEncrypted()){
            zFile.setPassword(password.toCharArray());
        }

        // 解压
        zFile.extractAll(dest);
        List<FileHeader> fileHeaders = zFile.getFileHeaders();
        List<File> extractFileList = new ArrayList<>();

        for (FileHeader fileHeader : fileHeaders) {
            if (fileHeader.isDirectory()){
                extractFileList.add(new File(destDir, fileHeader.getFileName()));
            }
        }
        return extractFileList;
    }

    public static List<File> deCompress(File zipFile, String dest) throws ZipException {
        return deCompress(zipFile, dest, password);
    }

}
