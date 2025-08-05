package com.vire.code.behavior.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;


@Component
@Slf4j
public class ModelLibraryImportUtil {


    private static String modelImportToolPath;

    @Value("${model.import-tools-path}")
    public void setEwxBinPath(String path) {
        modelImportToolPath = path;
    }

    public static String getModelLibraryJsonFile(String path) {
        try {
            String jsonFileName = UUID.fastUUID().toString(true) + ".json";
            String jsonFilePath = Paths.get(path, jsonFileName).toAbsolutePath().toString();
            String command = Paths.get(modelImportToolPath, "ModelImportTool") + " " + path + " " + jsonFilePath;
            log.info("解析模型库json,执行命令:{}", command);
            // 模型库解析程序10分钟超时
            int code = com.vire.code.base.utils.ExecUtil.exec(command, null, null, 10 * 60, "模型库解析", null);
            if (code != 0) {
                log.error("调用EXE程序解析模型库返回值错误, 返回值:{}", code);
                throw new ServiceException("解析模型库出现错误");
            }
            File file = new File(jsonFilePath);
            return file.toPath().toAbsolutePath().toString();
        } catch (Exception e) {
            log.error("调用EXE程序解析模型库执行异常", e);
            throw new ServiceException("解析模型库出现错误");
        }
    }

    public static String getModelLibraryJsonFileName(String path) {
        try {
            String jsonFileName = UUID.fastUUID().toString(true) + ".json";
            String jsonFilePath = Paths.get(path, jsonFileName).toAbsolutePath().toString();
            String command = Paths.get(modelImportToolPath, "ModelImportTool") + " " + path + " " + jsonFilePath;
            log.info("解析模型库json,执行命令:{}", command);
            // 模型库解析程序10分钟超时
            int code = com.vire.code.behavior.utils.ExecUtils.exec(command, null, null, 10 * 60, "模型库解析", null);
            if (code != 0) {
                log.error("调用EXE程序解析模型库返回值错误, 返回值:{}", code);
                throw new ServiceException("解析模型库出现错误");
            }
            File file = new File(jsonFilePath);
            return file.toPath().toAbsolutePath().toString();
        } catch (Exception e) {
            log.error("调用EXE程序解析模型库执行异常", e);
            throw new ServiceException("解析模型库出现错误");
        }
    }

    public static JSONObject readModelLibraryToJSON(String path) {
        File file = null;
        try {
            String jsonFileName = UUID.fastUUID().toString(true) + ".json";
            String jsonFilePath = Paths.get(path, jsonFileName).toString();
            String command = Paths.get(modelImportToolPath, "ModelImportTool") + " " + path + " " + jsonFilePath;
            log.info("导出模型库到json,执行命令:{}", command);
            // 模型库解析程序10分钟超时
            int code = ExecUtil.exec(command, null, null, 10 * 60, "模型库解析", null);
            if (code != 0) {
                log.error("调用EXE程序解析模型库返回值错误, 返回值:{}", code);
                throw new ServiceException("解析模型库出现错误");
            }
            file = new File(jsonFilePath);
            String json = IoUtil.readUtf8(Files.newInputStream(file.toPath()));
            return JSON.parseObject(json);
        } catch (Exception e) {
            log.error("调用EXE程序解析模型库执行异常", e);
            throw new ServiceException("解析模型库出现错误");
        } finally {
            if (Objects.nonNull(file)) {
                try {
                    FileUtil.del(file);
                } catch (Exception e) {
                    log.warn(String.format("删除模型库解析后的json文件失败, filePath:%s", file.getAbsoluteFile().getAbsoluteFile()), e);
                }
            }
        }
    }


    /**
     * 不删除文件，返回文件路径
     *
     * @param path
     * @return
     */
    public static String readModelLibraryToJSONAndRetPath(String path) {
        File file = null;
        try {
            String jsonFileName = UUID.fastUUID().toString(true) + ".json";
            String jsonFilePath = Paths.get(path, jsonFileName).toString();
            String command = Paths.get(modelImportToolPath, "ModelImportTool") + " " + path + " " + jsonFilePath;
            log.info("导出模型库到json,执行命令:{}", command);
            // 模型库解析程序10分钟超时
            int code = ExecUtil.exec(command, null, null, 10 * 60, "模型库解析", null);
            if (code != 0) {
                log.error("调用EXE程序解析模型库返回值错误, 返回值:{}", code);
                throw new ServiceException("解析模型库出现错误");
            }
            return jsonFilePath;
        } catch (Exception e) {
            log.error("调用EXE程序解析模型库执行异常", e);
            throw new ServiceException("解析模型库出现错误");
        }
    }

    private static String cutName(String name) {
        if (StringUtils.isNotBlank(name)) {
            name = name.trim();
            String[] split = name.split("\n");
            if (split.length > 1) {
                name = split[0];
            }
        }
        return name;
    }

    public static void main(String[] args) throws IOException {
//        ModelImport load = Native.load("D:\\EWX-v3.7.0-User\\EWX\\bin\\ModelImport", ModelImport.class);
//
//        String path = "C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model";
//        String s = load.ParseModelDB("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model");
//        System.out.println(s);
//
//        Memory memory = new Memory(path.length() + 1);
//        memory.setString(0,path);
//        Pointer p = load.ParseModelDB(memory);
//        System.out.println(p);

//        new ModelLibraryImportUtil().setEwxBinPath("D:\\EWX-v3.7.0-User\\EWX\\bin");
//
//        JSONObject json = readModelLibraryToJSON("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model");
//        System.out.println(json);

//        File file = new File("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\模型库状态管理V4.17.0.xlsx");
//        List<LibraryModelInfoImport> list = parseFromExcel(new FileInputStream(file));
//        System.out.println(list);

    }

}
