package com.vire.code.scenario.module.utils;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Paths;
import java.util.Map;

/**
 * 平台组件操作工具类
 * 添加组件
 * 删除组件
 * 组件属性编辑
 *
 * @author limeijin@vire.cn
 * @since 2024/9/5 14:14
 */
@Component
@Slf4j
public class ModelImportUtil {

    private static ModelImport instance;

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

    @PostConstruct
    public void init() {
        // ModelImport.dll
        String dllPath = "ModelImport";
        if (StringUtils.isNotBlank(ewxBinPath) && Platform.isWindows()) {
            // 加载前缀
            dllPath = Paths.get(ewxBinPath, dllPath).toAbsolutePath().toString();
        }
        loadDll(dllPath);
    }

    public void loadDll(String libName) {
        try {
            Native.setProtected(true);
            ModelImport origin = Native.load(libName, ModelImport.class);
            ModelJniInvokeManager.ModelInvocationHandler tmp = ModelJniInvokeManager.ModelInvocationHandler.getInstance(origin);
            instance = (ModelImport) Proxy.newProxyInstance(origin.getClass().getClassLoader(), origin.getClass().getInterfaces(), tmp);
        } catch (Throwable e) {
            log.error("加载动态库[平台组件编辑]失败：{}\n", libName, e);
        }
    }

    /**
     * @param moduleName 模型名称
     * @param outputFile 模型分类
     * @return
     */
    public static void parseModel(boolean isPlat, String moduleName, String moduleFile, String outputFile, String output) {
        try {
            log.debug("解析模型, isPlat:{}, moduleName:{}, moduleFile:{}, outputFile:{}", isPlat, moduleName, moduleFile, outputFile);
            if (isPlat) {
                instance.ParseSinglePlatformType(output, moduleFile, moduleName, outputFile);
            } else {
                instance.ParseSingleComponent(moduleFile, moduleName, outputFile);
            }
        } catch (Throwable e) {
            log.error("解析模型[动态库调用]异常", e);
            throw new ServiceException("解析模型异常");
        }
    }

    public static void parseIntegrationModel(boolean isPlat, String moduleName, String moduleFile, String outputFile) {
        try {
            log.debug("解析集成模型, isPlat:{}, moduleName:{}, moduleFile:{}, outputFile:{}", isPlat, moduleName, moduleFile, outputFile);
            if (isPlat) {
            } else {
                instance.ParseSingleIntergrateComponent(moduleFile, moduleName, outputFile);
            }
        } catch (Throwable e) {
            log.error("解析模型[动态库调用]异常", e);
            throw new ServiceException("解析模型异常");
        }
    }

    public static void parseDependencies(String modelLibraryRoot, String setupFile, String outputFile) {
        try {
            log.debug("解析模型依赖, modelLibraryRoot:{}, setupFile:{}, outputFile:{}", modelLibraryRoot, setupFile, outputFile);
            instance.ParseDependencies(modelLibraryRoot, setupFile, outputFile);
            if (!FileUtil.exist(outputFile)) {
                throw new ServiceException("解析模型依赖失败，未生成输出文件");
            }
        } catch (Throwable e) {
            log.error("解析模型依赖[动态库调用]异常", e);
            throw new ServiceException("解析模型依赖异常");
        }
    }

    @Deprecated
    public static void parsePlatList(String setupPath, String outputFile) {
        try {
            log.debug("解析模型库平台列表, setupPath:{}, outputFile:{},", setupPath, outputFile);
            instance.ParsePlatList(setupPath, outputFile, false);
            if (!FileUtil.exist(outputFile)) {
                throw new ServiceException("解析模型库平台列表，未生成输出文件");
            }
        } catch (Throwable e) {
            log.error("解析模型库平台列表[动态库调用]异常", e);
            throw new ServiceException("解析模型库平台列表异常");
        }
    }

    public static void parseModelList(String setupPath, String outputFile) {
        try {
            log.debug("解析模型库平台列表, setupPath:{}, outputFile:{},", setupPath, outputFile);
            instance.ParseModelList(setupPath, outputFile, false);
            if (!FileUtil.exist(outputFile)) {
                throw new ServiceException("解析模型库平台列表，未生成输出文件");
            }
        } catch (Throwable e) {
            log.error("解析模型库平台列表[动态库调用]异常", e);
            throw new ServiceException("解析模型库平台列表异常");
        }
    }

    public static void getIntegrateTypesObjToFile(Long libraryId, String outputPath) {
        try {
            log.debug("获取集成模型的参数json, libraryId:{}, outputPath:{}", libraryId, outputPath);
            File file = Paths.get(outputPath).getParent().toFile();
            if (!FileUtil.exist(file)) {
                FileUtil.mkdir(file);
            }
            instance.GetIntegrateTypesObjToFile(outputPath);
            if (!FileUtil.exist(outputPath)) {
                throw new ServiceException("获取集成模型的参数，未生成输出文件");
            }
        } catch (Throwable e) {
            log.error("获取集成模型的参数[动态库调用]异常", e);
            throw new ServiceException("获取集成模型的参数异常");
        }
    }

    public static void getNativeJson(String outputFile) {
        try {
            log.debug("获取原生组件参数信息, outputFile:{}", outputFile);
            instance.GetNativeTypesObjToFile(outputFile);
            if (!FileUtil.exist(outputFile)) {
                throw new ServiceException("获取原生组件参数信息，未生成输出文件");
            }
        } catch (Throwable e) {
            log.error("获取原生组件参数信息[动态库调用]异常", e);
            throw new ServiceException("获取原生模型的参数异常");
        }
    }

    public static void ParseSignature(String dbRoot, String tgtPath, String tgtSigType, String tgtSigName, String outputPath) {
        try {
            log.debug("获取目标特性, dbRoot:{}, tgtPath:{}, tgtSigType:{}, tgtSigName:{}, outputPath:{}", dbRoot, tgtPath, tgtSigType, tgtSigName, outputPath);
            instance.ParseSignature(dbRoot, tgtPath, tgtSigType, tgtSigName, outputPath);
            if (!FileUtil.exist(outputPath)) {
                throw new ServiceException("获取目标特性，未生成输出文件");
            }
        } catch (Throwable e) {
            log.error("获取目标特性[动态库调用]异常", e);
            throw new ServiceException("获取目标特性异常");
        }
    }

    public static Map<String, Object> GetModelSysMap() {
        Pointer pointer = instance.GetModelSysMap(true);
        try {
            log.debug("获取模型映射文件");
            String data = pointer.getString(0);
            return JSON.parseObject(data).getInnerMap();
        } catch (Throwable e) {
            log.error("获取模型映射文件[动态库调用]异常", e);
            throw new ServiceException("获取模型映射文件异常");
        } finally {
            ModelManagerCoreUtil.freeStr(pointer);
        }
    }

    /**
     * @param setupFile 入口文件
     * @param isPretty  是否格式化
     * @return JSON 文本
     */
    public static String parseDBALLP(String setupFile, boolean isPretty) {
        try {
            return instance.ParseDBAllP2(setupFile, isPretty);
        } catch (Throwable e) {
            log.error("解析模型[动态库调用]异常", e);
            throw new ServiceException("解析模型异常");
        }
    }

    public static void importNewModel(String dllFilePath, String agFilePath, String modelConfigFilePath, String modelClassify) {
        try {
            if (dllFilePath == null) {
                dllFilePath = "";
            }
            if (agFilePath == null) {
                agFilePath = "";
            }
            if (modelConfigFilePath == null) {
                modelConfigFilePath = "";
            }
            if (modelClassify == null) {
                modelClassify = "";
            }
            instance.ImportNewModel(dllFilePath, agFilePath, modelConfigFilePath, modelClassify);
        } catch (Throwable e) {
            log.error("导入模型类型[动态库调用]异常", e);
            throw new ServiceException("导入模型类型异常");
        }
    }

    public interface ModelImport extends Library {


        /**
         * 获取指定集成模型的参数json信息
         *
         * @param outputPath 输出结果
         * @return
         */
        int GetIntegrateTypesObjToFile(String outputPath);

        /**
         * 解析平台模型
         *
         * @param dbRoot
         * @param tgtPath
         * @param tgtName
         * @param outputPath
         * @return
         */
        int ParseSinglePlatformType(String dbRoot, String tgtPath, String tgtName, String outputPath);

        /**
         * 解析组件，返回组件的json
         *
         * @param tgtPath
         * @param tgtName
         * @param outputPath
         * @return
         */
        int ParseSingleComponent(String tgtPath, String tgtName, String outputPath);

        /**
         * 解析集成组件
         *
         * @param tgtPath
         * @param tgtName
         * @param outputPath
         * @return
         */
        int ParseSingleIntergrateComponent(String tgtPath, String tgtName, String outputPath);

        /**
         * 获取setup文件的依赖文件
         *
         * @param dbRoot     模型库根目录
         * @param setupPath  setup文件
         * @param outputPath 输出文件（依赖列表）
         * @return
         */
        int ParseDependencies(String dbRoot, String setupPath, String outputPath);

        /**
         * 根据setup.txt文件解析整个模型库的平台列表
         *
         * @param setupPath
         * @param outputPath
         * @param isPretty
         * @return
         */
        int ParsePlatList(String setupPath, String outputPath, boolean isPretty);

        /**
         * @param setupPath
         * @param outputPath
         * @param isPretty
         * @return
         */
        int ParseModelList(String setupPath, String outputPath, boolean isPretty);

        /**
         * 获取native.json
         *
         * @param outputPath
         * @return
         */
        int GetNativeTypesObjToFile(String outputPath);

        Pointer GetModelSysMap(boolean inFull);

        // 对目标特性进行简单的解析。当前仅获取constant（非acoustic）
        // 和spectrum_data （acoustic）
        // @param: DBRoot 模型库地址
        // @param: tgtPath 目标模型所在文件
        // @param: tgtSigType 目标特性类型，如 "radarSignature"。
        // @param: tgtSigName 目标模型名字。
        // @param: outputPath 输出的json目录。
        //     \li 非声学目标特性json示例：
        //     {
        //		"data": {
        //			"isSimpleMode": true,
        //			"unit" : "dbsm",
        //			"val" : 66
        //		    }
        //		}
        //     \li 声学目标特性json示例：
        //		{
        //			"data": [
        //			{
        //				"freq": 10,
        //					"freqUnit" : "hz",
        //					"noisePressure" : 50,
        //					"noisePressureUnit" : "dB_20uPa"
        //			},
        //		    {
        //		    	"freq": 100,
        //		    	"freqUnit" : "hz",
        //		    	"noisePressure" : 500,
        //		    	"noisePressureUnit" : "dB_20uPa"
        //		    }
        //			]
        //		}
        // @return： 0成功， etc失败
        int ParseSignature(String DBRoot, String tgtPath, String tgtSigType, String tgtSigName, String outputPath);

        String ParseDBAllP2(String aSetupPath, boolean isPretty);

        boolean ImportNewModel(String dllFilePath, String agFilePath, String modelConfigFilePath, String modelClassify);
    }

    public static void main(String[] args) throws IOException {
        new ModelImportUtil().init();
//        parsPlat();
//        getIntegrateTypesObjToFile();
//        getNativeJson();

        String s = parseDBALLP("D:\\WorkdirHDD\\Products\\dasim_cloud_product\\tmp\\scenario\\tmpFile\\ModelLibraryCache\\24d88f1f5ff645e28811e7f722f4660e\\ExampleLibrary\\b3736eaf492d4b5dada8b24f494e5f3a.txt", false);
        System.out.println(s);
    }

    private static void getNativeJson() {
        String outputFile = "D:\\workspace_lhr\\tmp\\native.json";
        getNativeJson(outputFile);
        System.out.println();
    }

}
