package com.vire.code.behavior.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.http.ContentType;
import com.vire.code.behavior.config.MinioConfig;
import com.vire.code.exception.ServiceException;
import com.vire.code.behavior.utils.FileUtils;
import io.minio.*;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Component
@Slf4j
public class MinioUtils {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    MinioConfig minioConfig;

    /**
     * 文件下载
     *
     * @param fileName   文件名
     * @param bucketName bucket名称
     * @param response
     */
    public void downloadFile(String fileName, String bucketName, HttpServletResponse response) {
        InputStream inputStream = null;
        OutputStream outputStream = null;

        try {
            outputStream = response.getOutputStream();
            if (StringUtils.isBlank(fileName)) {
                response.setHeader("Content-type", "text/html;charset=UTF-8");
                String data = "文件下载失败";
                outputStream.write(data.getBytes("utf-8"));
                return;
            }
            //获取文件对象
            inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(fileName).build());
            byte buf[] = new byte[1024];
            int length = 0;
            response.reset();
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName.substring(fileName.lastIndexOf("/") + 1), "UTF-8"));
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("utf-8");

            //输出文件
            while ((length = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, length);
            }
            inputStream.close();


        } catch (Exception e) {
            response.setHeader("Content-type", "text/html;charset=UTF-8");
            String data = "文件下载失败";
            try {
                outputStream.write(data.getBytes("utf-8"));
            } catch (Exception e1) {
                log.error(e1.getMessage());
            }
        } finally {
            try {
                outputStream.close();
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
    }


    /**
     * 文件下载, 下载到指定路径下面
     *
     * @param fileName   文件名
     * @param bucketName bucket名称
     * @param filePath
     */
    public void downloadFile(String fileName, String bucketName, String filePath) {
        InputStream inputStream = null;
        OutputStream outputStream = null;

        try {
            if (StringUtils.isBlank(fileName)) {
                log.error("文件名不能为空");
                return;
            }

            if (StringUtils.isBlank(filePath)) {
                log.error("下载路径不能为空");
                return;
            }

            File file = new File(filePath);
            if (!file.exists()) {
                if (!file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                file.createNewFile();
            }

            //获取文件对象
            inputStream = minioClient.getObject(GetObjectArgs.builder().object(fileName).bucket(bucketName).build());
            outputStream = new FileOutputStream(file);
            IoUtil.copy(inputStream, outputStream);

        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            try {
                if (null != inputStream) inputStream.close();
                if (null != outputStream) outputStream.close();
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
    }

    /**
     * 文件下载, 下载到指定路径下面
     *
     * @param minioPath 文件名
     * @param filePath
     */
    public void downloadFile(String minioPath, String filePath) {
        InputStream inputStream = null;
        OutputStream outputStream = null;

        try {
            if (StringUtils.isBlank(minioPath)) {
                log.error("minio路径不能为空");
                return;
            }

            if (StringUtils.isBlank(filePath)) {
                log.error("下载路径不能为空");
                return;
            }

            File file = new File(filePath);
            if (!file.exists()) {
                if (!file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                file.createNewFile();
            }

            // 地址格式为：http://192.168.1.62:9000/vire-model/20241205a96b78f45e5b4af5bfb2a7fa2f2e3b41.txt
            // 获取桶
            //获取文件对象
            inputStream = minioClient.getObject(GetObjectArgs.builder().object(getMinioFileName(minioPath)).bucket(getMinioBucketName(minioPath)).build());
            outputStream = new FileOutputStream(file);
            IoUtil.copy(inputStream, outputStream);

        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            try {
                inputStream.close();
                outputStream.close();
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
    }

    /**
     * 获取minio文件的输入流
     *
     * @param minioPath 文件名
     */
    public InputStream getFileInputStream(String minioPath) {
        InputStream is = null;

        try {
            if (StringUtils.isBlank(minioPath)) {
                log.error("minio路径不能为空");
                return is;
            }

            is = minioClient.getObject(GetObjectArgs.builder().object(getMinioFileName(minioPath)).bucket(getMinioBucketName(minioPath)).build());
            return is;
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return is;
    }

    /**
     * 上传文件
     *
     * @return 新的文件名
     */
    public String uploadFile(MultipartFile file, String bucketName) {
        try {
            return uploadFile(file, bucketName, FileUtils.randomFileNameByDate());
        } catch (Exception e) {
            log.error("上传文件出错", e);
        }

        return "";
    }


    /**
     * 指定文件名上传文件
     *
     * @return 新的文件名
     */
    public String uploadFile(MultipartFile file, String bucketName, String fileName) {
        try {

            existBucket(bucketName);

            String originalFilename = file.getOriginalFilename();
            String finalName = fileName + "." + FileUtil.getSuffix(originalFilename);
            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(finalName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            //构建url
            return finalName;
        } catch (Exception e) {
            log.error("上传文件出错", e);
            e.printStackTrace();
        }

        return "";
    }

    /**
     * 判断bucket是否存在，不存在则创建
     *
     * @param bucketName
     */
    public void existBucket(String bucketName) {

        try {
            Boolean exist = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exist) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }
        } catch (Exception e) {
            log.error("创建bucket失败！", e);
        }
    }


    /**
     * 删除文件
     *
     * @param fileName
     * @param bucketName
     */
    public void deleteFile(String fileName, String bucketName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(fileName).build());
        } catch (Exception e) {
            log.error("删除minio文件失败", e.getMessage());
            throw new ServiceException("删除minio文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件名
     *
     * @param minioPath
     */
    public static String getMinioFileName(String minioPath) {
        if (StringUtils.isBlank(minioPath)) return null;
        if (!minioPath.startsWith("http")) return minioPath;
        String[] split = minioPath.split("/");
        StringBuilder builder = new StringBuilder();
        for (int i = 4; i < split.length; i++) {
            builder.append(split[i]);
            if (i != split.length - 1) {
                builder.append("/");
            }
        }
        return builder.toString();
    }

    /**
     * 根据minio获取文件桶名
     *
     * @param minioPath
     */
    public String getMinioBucketName(String minioPath) {
        if (StringUtils.isBlank(minioPath)) return null;
        // 默认模型的桶, 功能还未修改完成, 兼容老数据
        if (!minioPath.startsWith("http")) return minioConfig.getBucketNameModel();
        String[] split = minioPath.split("/");
        StringBuilder builder = new StringBuilder();
        for (int i = 3; i < 4; i++) {
            builder.append(split[i]);
        }
        return builder.toString();
    }


    /**
     * 根据minio地址拷贝内容并重新上传
     *
     * @param minioPath
     */
    public String putStrToMinio(String minioPath) {

        String fileName = FileUtils.randomFileNameByDate() + "." + FileUtil.getSuffix(minioPath);
        InputStream fileInputStream = getFileInputStream(minioPath);
        String content = IoUtil.read(fileInputStream, Charset.defaultCharset());
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        InputStream is = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketNameModel())
                    .object(fileName)
                    .stream(is, bytes.length, -1)
                    .contentType(ContentType.TEXT_PLAIN.getValue())
                    .build());

            //构建url
            return fileName;
        } catch (ErrorResponseException e) {
            e.printStackTrace();
        } catch (InsufficientDataException e) {
            e.printStackTrace();
        } catch (InternalException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (InvalidResponseException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (ServerException e) {
            e.printStackTrace();
        } catch (XmlParserException e) {
            e.printStackTrace();
        }finally {
            try {
                is.close();
                fileInputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 上传文件
     *
     * @return 新的文件名
     */
    public String setModelBucketPath(String uri) {
        return minioConfig.getEndpoint() + "/" + minioConfig.getBucketNameModel() + "/" + uri;
    }
    /**
     * 上传文件
     *
     * @return 新的文件名
     */
    public String setScenBucketPath(String uri) {
        return minioConfig.getEndpoint() + "/" + minioConfig.getBucketNameScenario() + "/" + uri;
    }
}
