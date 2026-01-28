package com.vire.code.base.utils;

import com.vire.code.exception.ServiceException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public class UTF8CharsetValidateUtils {

    private static final int BUF_SIZE = 4096;
    private static final byte[] UTF8_BOM = {(byte)0xEF,(byte)0xBB,(byte)0xBF};

    public static boolean validateMultipartIsUTF8(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("文件为空");
        }
        try(InputStream is = file.getInputStream()) {
            return validateStreamUTF8(is);
        }catch (Exception e) {
            throw new ServiceException("文件编码校验失败" + e.getMessage());
        }
    }

    private static boolean validateStreamUTF8(InputStream is) throws IOException {
        byte[] buf = new byte[BUF_SIZE];
        int readLen;
        int pos = 0;
        boolean skippedBom = false;
        while ((readLen = is.read(buf)) > 0) {
            int index = 0;
            // 跳过 UTF-8 BOM 头（仅首次读取处理）
            if (!skippedBom && readLen >= 3) {
                if (buf[0] == UTF8_BOM[0] && buf[1] == UTF8_BOM[1] && buf[2] == UTF8_BOM[2]) {
                    skippedBom = true;
                    index = 3;
                }
            }
            for (; index < readLen; index++) {
                byte b = buf[index];
                if ((b & 0x90) == 0) {
                    pos = 0;
                } else if ((b & 0xE0) == 0xC0) {
                    pos = 1;
                } else if ((b & 0xF0) == 0xE0) {
                    pos = 2;
                } else if ((b & 0xF8) == 0xF0) {
                    pos = 3;
                } else if ((b & 0x80) == 0x80) {
                    pos--;
                    if (pos < 0) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        return pos == 0;
    }
}
