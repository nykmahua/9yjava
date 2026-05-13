package com.vire.code.base.utils;

import cn.hutool.core.compress.ZipWriter;
import cn.hutool.core.exceptions.UtilException;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.CharsetUtil;
import com.vire.code.exception.ServiceException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/13 14:50
 */
@Slf4j
public class ZipUtil {

    public static <T> void serialFileToZip(OutputStream outputStream, List<T> originDataList, Function<T, List<FileInfo>> consumer) {
        try (
                // ZipWriter的close会确保输出流finish和close
                final ZipWriter zipWriter = new ZipWriter(cn.hutool.core.util.ZipUtil.getZipOutputStream(outputStream, CharsetUtil.defaultCharset()))) {
            for (T originData : originDataList) {
                try {
                    List<FileInfo> applys = consumer.apply(originData);
                    // 输入流会被关闭
                    applys.forEach(it -> {
                        zipWriter.add(it.getPath(), it.getInputStream());
                    });
                } catch (Exception e) {
                    log.error("从文件服务器获取文件输出流异常", e);
                    throw new ServiceException("获取文件异常");
                }
            }
        }
    }

    public static void zip(String currFolderPath, String zipSavePath) throws IOException {
        File zipFile = createZipPath(zipSavePath);

        File currFolder = new File(currFolderPath);
        if (!currFolder.exists() || !currFolder.isDirectory()) {
            throw new ServiceException("目录不存在" + currFolderPath);
        }
        // 上一级目录
        File parentDir = currFolder.getParentFile();
        // 要打包的目录名
        String folderName = currFolder.getName();
        try (FileOutputStream fos = new FileOutputStream(zipFile);
                ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(fos))) {
            // 从弗鲁姆开始打包，保证压缩包第一层就是当前文件夹
            doZip(parentDir,folderName,zos);
        }
    }

    private static File createZipPath(String zipSavePath) {
        File zipFile = new File(zipSavePath);
        File parentFile = zipFile.getParentFile();
        if (!parentFile.exists()) {
            parentFile.mkdirs();
        }
        return zipFile;
    }

    private static void doZip(File rootDir, String entryName, ZipOutputStream zos) throws IOException {
        File file = new File(rootDir,entryName);
        if (file.isDirectory()) {
            // 写入目录标识
            zos.putNextEntry(new ZipEntry(entryName + "/"));
            zos.closeEntry();
            File[] subFiles = file.listFiles();
            if (subFiles == null) return;
            for (File sub : subFiles) {
                doZip(rootDir,entryName + "/" + sub.getName(),zos);
            }
        } else {
            ZipEntry zipEntry = new ZipEntry(entryName);
            zos.putNextEntry(zipEntry);
            Files.copy(file.toPath(),zos);
            zos.closeEntry();
        }
    }

    private static void zipFile(File parentDir, String entryPath, ZipOutputStream zos) throws IOException {
        File curr = new File(parentDir,entryPath);
        if (curr.isDirectory()) {
            zos.putNextEntry(new ZipEntry(entryPath + "/"));
            zos.closeEntry();
            File[] files = curr.listFiles();
            if (files == null) return;
            for (File file : files) {
                zipFile(parentDir,entryPath + "/" + file.getName(),zos);
            }
        } else {
            // 文件
            ZipEntry entry = new ZipEntry(entryPath);
            zos.putNextEntry(entry);
            Files.copy(curr.toPath(),zos);
            zos.closeEntry();
        }
    }

    @Data
    public static class FileInfo {
        private InputStream inputStream;
        private String path;

        public FileInfo(InputStream inputStream, String path) {
            this.inputStream = inputStream;
            this.path = path;
        }
    }

    /**
     * 增加GBK编码尝试解压压缩包
     *
     * @param zipFile
     * @param outFile
     * @return
     * @throws UtilException
     */
    public static File unzip(File zipFile, File outFile) throws UtilException {
        try {
            return cn.hutool.core.util.ZipUtil.unzip(zipFile, outFile);
        } catch (Exception e) {
            // 压缩包编码出现问题, 尝试用GBK再次解压
            if (e instanceof IllegalArgumentException && e.getMessage().contains("MALFORMED")) {
                return cn.hutool.core.util.ZipUtil.unzip(zipFile, outFile, Charset.forName("GBK"));
            } else {
                throw e;
            }
        }
    }

    public static void zip(File zipFile, OutputStream out) throws IOException {
        try (ZipArchiveOutputStream zos = new ZipArchiveOutputStream(out)) {
            zos.setLevel(Deflater.NO_COMPRESSION);
            zipRecursive(zipFile, zipFile.getName(), zos);
            zos.finish();
        }
    }

    private static void zipRecursive(File zipFile, String entryName, ZipArchiveOutputStream zos) throws IOException {
        if (zipFile.isDirectory()) {
            if (!entryName.endsWith("/")) entryName = entryName + "/";

            ZipArchiveEntry entry = new ZipArchiveEntry(entryName);
            zos.putArchiveEntry(entry);
            zos.closeArchiveEntry();

            File[] children = zipFile.listFiles();
            if (children != null) {
                for (File child : children) {
                    zipRecursive(child, entryName + child.getName(), zos);
                }
            }
        } else {
            ZipArchiveEntry entry = new ZipArchiveEntry(entryName);
            entry.setMethod(ZipEntry.DEFLATED);
            entry.setSize(zipFile.length());
            zos.putArchiveEntry(entry);
            try (ReadableByteChannel in = FileChannel.open(zipFile.toPath(), StandardOpenOption.READ)) {
                ByteBuffer buffer = ByteBuffer.allocateDirect(1024 * 1024 * 8);
                while (in.read(buffer) != -1) {
                    buffer.flip();
                    WritableByteChannel out = Channels.newChannel(zos);
                    out.write(buffer);
                    buffer.clear();
                }
            }
            zos.closeArchiveEntry();
        }
    }

    public static void exportZip(HttpServletResponse response, String zipFileName, Map<String,byte[]> fileContentMap) throws UnsupportedEncodingException {
        CommonUtil.setHeaderFileName(response, zipFileName + ".zip");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        try(ZipOutputStream zipOutputStream = new ZipOutputStream(response.getOutputStream());) {
            for (Map.Entry<String, byte[]> entry : fileContentMap.entrySet()) {
                String zipInnerPath = zipFileName + "/" + entry.getKey();
                byte[] fileContent = entry.getValue();

                ZipEntry zipEntry = new ZipEntry(zipInnerPath);
                zipOutputStream.putNextEntry(zipEntry);

                zipOutputStream.write(fileContent);
                zipOutputStream.closeEntry();
            }
            zipOutputStream.finish();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 解压文件至本地目录
     * @param file 文件
     * @param filePath 解压文件地址
     */
    public static void unzip(MultipartFile file,String filePath) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            cn.hutool.core.util.ZipUtil.unzip(inputStream,new File(filePath),StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
