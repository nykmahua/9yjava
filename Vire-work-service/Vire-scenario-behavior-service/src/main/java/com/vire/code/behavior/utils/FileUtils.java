package com.vire.code.behavior.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.vire.code.exception.ServiceException;
import org.apache.http.entity.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * 文件工具类
 */
public class FileUtils {

    private static final Logger log = LoggerFactory.getLogger(ExecUtil.class);


    /**
     * 生成随机文件
     *
     * @param pre    文件前缀
     * @param suffix 文件后缀   如.txt
     * @return 返回文件
     */
    public static File createTempFile(String pre, String suffix) {
        // 目录
        String randomPath = LocalCacheUtil.obtainModelLibraryCacheRandomPath();
        File tempDist = new File(randomPath);
        File txtTemp = cn.hutool.core.io.FileUtil.createTempFile("vire", suffix, tempDist, false);
        return txtTemp;
    }

    /**
     * @param suffix
     * @return
     */
    public static File createTempFile(String suffix) {
        return createTempFile("vire", suffix);
    }

    /**
     * 生成json文件
     *
     * @return
     */
    public static File createTempJsonFile() {
        return createTempFile("vire", ".json");
    }

    /**
     * 生成txt文件
     *
     * @return
     */
    public static File createTempTxtFile() {
        return createTempFile("vire", ".txt");
    }

    /**
     * File转MultipartFile
     */
    public static MultipartFile fileToMultipartFile(File file) {
        try {
            return new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), new FileInputStream(file));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * MultipartFile转File
     */
    public static File multipartFileToFile(MultipartFile multipartFile) {

        // 得到上传文件后缀
        String filePath = getTmpDirPath() + File.separator + IdUtil.fastSimpleUUID() + File.separator + multipartFile.getOriginalFilename();
        if (FileUtil.exist(filePath)) {
            throw new ServiceException("已存在相同名称服务包");
        }
        File file = new File(filePath);
        // 新生成的文件名称
        try {
            multipartFile.transferTo(file);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return file;
    }

    public static String randomFileNameByDate() {
        StringBuilder builder = new StringBuilder();
        builder.append(DateUtil.format(DateUtil.date(), "yyyy/MM/dd"));
        builder.append("/");
        builder.append(IdUtil.fastSimpleUUID());
        return builder.toString();
    }

    public static String fileNameByDate(String fileName) {
        StringBuilder builder = new StringBuilder();
        builder.append(DateUtil.format(DateUtil.date(), "yyyy/MM/dd"));
        builder.append("/");
        builder.append(fileName);
        return builder.toString();
    }


    /**
     * 根据minio文件路径获取minio文件名，不带后缀。如：2024/12/22/filename 这种
     * @param minioPath
     * @return
     */
    public static String getMinioFileNameWithNoSuffix(String minioPath) {
        String fileName = MinioUtils.getMinioFileName(minioPath);
        String[] split = fileName.split("\\.");
        if (split.length == 1) throw new ServiceException("目录");
        return split[0];
    }

    /**
     * 根据文件路径获取文件名，不带后缀
     * @param filePath
     * @return
     */
    public static String getFileNameWithNoSuffix(String filePath) {
        String name = FileUtil.getName(filePath);
        String[] split = name.split("\\.");
        if (split.length == 1) throw new ServiceException("目录");
        return split[0];
    }

    public static String getTmpDirPath() {
        return System.getProperty("java.io.tmpdir");
//        return System.getProperty("user.dir") + File.separator + "temp";
    }
}
