package com.vire.code.base.common;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/3 14:02
 */
@SuppressWarnings("ALL")
public class InputStreamMultipartFile implements MultipartFile {

    private String filedName;
    private InputStream is;
    private String originalName = "";
    private long size = -1;
    private String contentType = null;

    @SneakyThrows
    public InputStreamMultipartFile(String filedName, File file) {
        this.filedName = filedName;
        this.is = new FileInputStream(file);
        this.originalName = file.getName();
        this.size = file.length();
    }


    public InputStreamMultipartFile(String filedName, InputStream is, String originalName, long size) {
        this.filedName = filedName;
        this.is = is;
        this.size = size;
        this.originalName = originalName;
    }

    @Override
    public String getName() {
        return filedName;
    }

    @Override
    public String getOriginalFilename() {
        return originalName;
    }

    @Override
    public String getContentType() {
        return StringUtils.isEmpty(contentType) ? MediaType.APPLICATION_OCTET_STREAM_VALUE : contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    @SneakyThrows
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public long getSize() {
        return size;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return IoUtil.readBytes(is);
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return is;
    }

    @Override
    public void transferTo(@Nullable File dest) throws IOException, IllegalStateException {
        FileUtil.writeFromStream(is, dest, true);
    }
}
