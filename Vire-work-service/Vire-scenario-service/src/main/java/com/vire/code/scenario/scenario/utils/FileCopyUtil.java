package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.sun.jna.Platform;
import com.vire.code.exception.ServiceException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/3 14:49
 */
@Slf4j
//@Component
public class FileCopyUtil {

//    @PostConstruct
//    private static void init() {
//        testPermission();
//    }

    private static void testPermission() {
        File target = new File(FileUtil.getTmpDir(), UUID.fastUUID().toString(true));
        File link = new File(FileUtil.getTmpDir(), UUID.fastUUID().toString(true));
        try {
            linkFile(target, link);
        } catch (Exception e) {
            if (Platform.isWindows()) {
                log.error("不能创建符号链接，请使用管理员身份运行", e);
            } else {
                log.error("不能创建符号链接，请请检查是否有权限创建符号链接", e);
            }
            System.exit(-1);
        } finally {
            FileUtil.del(target);
            FileUtil.del(link);
        }
    }

    @SneakyThrows
    public static void linkFile(File target, File link) {
        File parentDestFile = link.getParentFile();
        if (!parentDestFile.exists()) {
            FileUtil.mkdir(link.getParentFile().toPath());
        }
        log.info("创建符号链接,target:{},link:{}", target, link);
        if (link.exists()) {
            log.info("目标文件已经存在，尝试删除");
            try {
                Files.delete(link.toPath());
            } catch (Exception e) {
                log.error("目标文件删除失败", e);
                throw new ServiceException("关联文件失败");
            }
        }

        try {
            Files.createSymbolicLink(link.toPath(), target.toPath());
        } catch (FileAlreadyExistsException ignored) {

        }

    }

}
