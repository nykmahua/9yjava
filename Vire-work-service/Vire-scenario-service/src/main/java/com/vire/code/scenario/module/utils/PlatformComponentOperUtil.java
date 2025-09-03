package com.vire.code.scenario.module.utils;

import com.alibaba.fastjson.JSONObject;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Paths;

import static com.vire.code.scenario.module.utils.ModelManagerCoreUtil.release;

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
public class PlatformComponentOperUtil {

    private static PlatformComponentEdit instance;

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

    @PostConstruct
    public void init() {
        // ParamEdit.dll
        String dllPath = "ParamEdit";
        if (StringUtils.isNotBlank(ewxBinPath) && Platform.isWindows()) {
            // 加载前缀
            dllPath = Paths.get(ewxBinPath, dllPath).toAbsolutePath().toString();
        }
        loadDll(dllPath);
    }

    public void loadDll(String libName) {
        try {
            Native.setProtected(true);
            PlatformComponentEdit origin = Native.load(libName, PlatformComponentEdit.class);
            ModelJniInvokeManager.ModelInvocationHandler tmp = ModelJniInvokeManager.ModelInvocationHandler.getInstance(origin);
            instance = (PlatformComponentEdit) Proxy.newProxyInstance(origin.getClass().getClassLoader(), origin.getClass().getInterfaces(), tmp);
        } catch (Throwable e) {
            log.error("加载动态库[平台组件编辑]失败：{}\n", libName, e);
        }
    }

    /**
     * @param moduleName     模型名称
     * @param classification 模型分类
     * @return
     */
    public static void addModel(String moduleName, String classification, String outputFile) {
        log.debug("添加模型, moduleName:{}, classification:{}, outputFile:{}", moduleName, classification, outputFile);
        release("添加模型", instance.NewModel(moduleName, classification, outputFile));
    }

    /**
     * 复制模型
     *
     * @param dbRoot       模型库地址，用于查找组件模型的脚本，避免拷贝。
     * @param entryFile    入口文件
     * @param srcModelName 模型名称
     * @param newModelName 新模型名称
     * @param newFileName  新文件名称
     * @param parentType   模型父类型
     * @param srcFilePath  原文件路径（相对路径）
     * @return
     * @brief 复制模型
     */
    public static void copyModel(String dbRoot, String entryFile, String srcModelName,
                                 String newModelName, String newFileName,
                                 String parentType, String srcFilePath) {
        log.debug("复制模型, dbRoot:{}, entryFile:{}, srcModelName:{}, newModelName:{}, newFileName:{}, parentType:{}, srcFilePath:{}",
                dbRoot, entryFile, srcModelName, newModelName, newFileName, parentType, srcFilePath);
        release("复制模型", instance.ModelCopy(dbRoot, entryFile, srcModelName, newModelName, newFileName, parentType, srcFilePath));
    }

    public static void addIntegrationModel(String moduleName, String name, String category, String outputFile) {
        log.debug("添加集成模型, moduleName:{}, name:{}, category:{}, outputFile:{}", moduleName, name, category, outputFile);
        release("添加集成模型", instance.NewModelBlank(moduleName, name, category, outputFile));
    }

    /**
     * 删除组件(平台模型类型/组件模型类型)
     *
     * @param dbRoot        模型库目录
     * @param setupFilePath 模型库setup.txt文件位置
     * @param modelName     模型名称
     */
    public static void delModelType(String dbRoot,
                                    String setupFilePath,
                                    String modelName) {
        log.debug("删除模型, dbRoot:{}, dbJsonFilePath:{}, tgtPlatType:{}",
                dbRoot, setupFilePath, modelName);
        release("删除模型", instance.DelModelType(dbRoot, setupFilePath, modelName));
    }

    /**
     * 平台添加组件
     *
     * @param dbRoot
     * @param dbJsonFilePath
     * @param tgtPlatType
     * @param tgtPlatPath
     * @param tgtCompName
     * @param tgtCompType
     */
    public static ComponentInfo addComponent(String dbRoot,
                                             String dbJsonFilePath,
                                             String tgtPlatType, String tgtPlatPath,
                                             String tgtCompName, String tgtCompType) {
        log.debug("平台添加组件, dbRoot:{}, dbJsonFilePath:{}, tgtPlatType:{}, tgtPlatPath:{}, tgtCompName:{}, tgtCompType:{}",
                dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtCompName, tgtCompType);
        JSONObject data = release("添加组件", instance.AddComponent(dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtCompName, tgtCompType));
        return JsonObjectUtil.readValue(data.toJSONString(), ComponentInfo.class);
    }

    public static void addIntegrationComponent(String dbRoot, String dbJsonFilePath,
                                               String tgtPlatType, String tgtPlatPath,
                                               String tgtCompName, String tgtCompType, String tgtCompCls) {
        log.debug("平台添加集成组件, dbRoot:{}, dbJsonFilePath:{}, tgtPlatType:{}, tgtPlatPath:{}, tgtCompName:{}, tgtCompType:{}, tgtCompCls:{}",
                dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtCompName, tgtCompType, tgtCompCls);
        release("平台添加集成组件", instance.AddIntergrateComponent(dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtCompName, tgtCompType, tgtCompCls));
    }

    /**
     * 平台删除组件
     *
     * @param dbRoot
     * @param compDependJsonObj
     * @param tgtPlatType
     * @param tgtPlatPath
     * @param tgtCompName
     */
    public static void delComponent(String dbRoot,
                                    String compDependJsonObj,
                                    String tgtPlatType, String tgtPlatPath,
                                    String tgtCompName) {
        log.debug("平台删除组件, dbRoot:{}, compDependJsonObj:{}, tgtPlatType:{}, tgtPlatPath:{}, tgtCompName:{}",
                dbRoot, compDependJsonObj, tgtPlatType, tgtPlatPath, tgtCompName);
        release("平台删除组件", instance.DelComponent(dbRoot, compDependJsonObj, tgtPlatType, tgtPlatPath, tgtCompName));
    }


    public static void delIntegrationComponent(String dbRoot,
                                               String compDependJsonObj,
                                               String tgtPlatType, String tgtPlatPath,
                                               String tgtCompName) {
        log.debug("平台删除集成组件, dbRoot:{}, compDependJsonObj:{}, tgtPlatType:{}, tgtPlatPath:{}, tgtCompName:{}",
                dbRoot, compDependJsonObj, tgtPlatType, tgtPlatPath, tgtCompName);
        release("平台删除集成组件", instance.DelIntergrateComponent(dbRoot, compDependJsonObj, tgtPlatType, tgtPlatPath, tgtCompName));
    }

    /**
     * 平台添加内部链接
     *
     * @param dbRoot
     * @param tgtPlatType
     * @param tgtPlatPath
     * @param srcCompName
     * @param tgtCompName
     */
    public static void addInternalLink(String dbRoot,
                                       String tgtPlatType, String tgtPlatPath,
                                       String srcCompName, String tgtCompName) {
        log.debug("平台添加内部链接, dbRoot:{}, tgtPlatType:{}, tgtPlatPath:{}, srcCompName:{}, tgtCompName:{}",
                dbRoot, tgtPlatType, tgtPlatPath, srcCompName, tgtCompName);
        release("添加内部链接", instance.AddInternalLink(dbRoot, tgtPlatType, tgtPlatPath, srcCompName, tgtCompName));
    }

    /**
     * 平台删除内部链接
     *
     * @param dbRoot
     * @param tgtPlatType
     * @param tgtPlatPath
     * @param srcCompName
     * @param tgtCompName
     */
    public static void delInternalLink(String dbRoot,
                                       String tgtPlatType, String tgtPlatPath,
                                       String srcCompName, String tgtCompName) {
        log.debug("平台删除内部链接, dbRoot:{}, tgtPlatType:{}, tgtPlatPath:{}, srcCompName:{}, tgtCompName:{}",
                dbRoot, tgtPlatType, tgtPlatPath, srcCompName, tgtCompName);
        release("删除内部链接", instance.DelInternalLink(dbRoot, tgtPlatType, tgtPlatPath, srcCompName, tgtCompName));
    }

    public static void editComponentParam(String label, String dbRoot,
                                          String tgtPlatType, String tgtPlatPath,
                                          String tgtCompName,
                                          String tgtParamName, String tgtParamVal, String tgtParamLevel) {
        tgtParamVal = tgtParamVal.trim();
        log.debug("平台编辑组件参数, dbRoot:{}, tgtPlatType:{}, tgtPlatPath:{}, tgtCompName:{}, tgtParamName:{}, tgtParamVal:{}, tgtParamLevel:{}",
                dbRoot, tgtPlatType, tgtPlatPath, tgtCompName, tgtParamName, tgtParamVal, tgtParamLevel);
        release("参数【" + label + "】修改", instance.PlatParamEdit(dbRoot, tgtPlatType, tgtPlatPath, tgtCompName, tgtParamName, tgtParamVal, tgtParamLevel));
    }

    public static void editComponentSelfParam(String label, String dbRoot,
                                              String tgtCompPath, String tgtCompType,
                                              String tgtParamName, String tgtParamVal, String tgtParamLevel) {
        tgtParamVal = tgtParamVal.trim();
        log.debug("编辑组件参数, dbRoot:{}, tgtCompPath:{}, tgtCompType:{}, tgtParamName:{}, tgtParamVal:{}, tgtParamLevel:{}",
                dbRoot, tgtCompPath, tgtCompType, tgtParamName, tgtParamVal, tgtParamLevel);
        release("参数【" + label + "】修改", instance.CompParamEdit(dbRoot, tgtCompPath, tgtCompType, tgtParamName, tgtParamVal, tgtParamLevel));
    }

    public static void modelNameEditSimple(String dbRoot, String entryFile, String srcModelName, String desModelName) {
        log.debug("编辑模型名称, dbRoot:{}, entryFile:{}, srcModelName:{}, desModelName:{}", dbRoot, entryFile, srcModelName, desModelName);
        release("编辑模型名称", instance.ModelNameEditSimple(dbRoot, entryFile, srcModelName, desModelName));
    }

    public static void editSigInfo(String dbRoot, String tgtPath, String tgtSigType, String tgtSigName, String jsonData) {
        log.debug("编辑目标特性, dbRoot:{}, tgtPath:{}, tgtSigType:{}, tgtSigName:{}, jsonData:{}", dbRoot, tgtPath, tgtSigType, tgtSigName, jsonData);
        release("编辑目标特性", instance.EditSigInfo(dbRoot, tgtPath, tgtSigType, tgtSigName, jsonData));
    }

    public interface PlatformComponentEdit extends Library {

        /**
         * 为指定平台类型添加目标组件
         *
         * @param dbRoot         模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param dbJsonFilePath 模型库json地址，该json中必须包含目标组件类型的信息。
         *                       如
         *                       \\{"componentTypes": [{"paraModule": {"classification": "实体模型.平台组件模型.运动组件.简易飞行组件",
         *                       \\"module" : "A_MOVER"
         *                       \\"moduleType" : "EquipmentModule"
         *                       \\"packageModule" : "Modeling_Model"
         *                       \\"parentType" : "",
         *                       \\"side" : "",
         *                       \\"sourceFile" : "test/plat_component_edit_air_mover.txt",
         *                       \\"state" : "",
         *                       \\"type" : "moverType"}}]}
         * @param tgtPlatType    添加组件的平台\em 类型 。
         * @param tgtPlatPath    待编辑平台所在文件，该文件可不在DBRoot下。
         * @param tgtCompName    待添加的组件名。对匿名组件如mover、fuel而言，此字段无效。
         * @param tgtCompType    待添加的组件类型，该类型应存在dbJsonFilePath信息与DBRoot脚本。
         * @return
         * @brief 为指定平台类型添加目标组件
         */
        Pointer AddComponent(String dbRoot,
                             String dbJsonFilePath,
                             String tgtPlatType, String tgtPlatPath,
                             String tgtCompName, String tgtCompType);

        /**
         * 添加集成模型组件的接口
         *
         * @param DBRoot         模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param dbJsonFilePath 模型库json地址，该json中必须包含目标组件类型的信息
         * @param tgtPlatType    添加组件的平台\em 类型 。
         * @param tgtPlatPath    待编辑平台所在文件，该文件可不在DBRoot下。
         * @param tgtCompName    待添加的组件名。对匿名组件如mover、fuel而言，此字段无效。
         * @param tgtCompType    待添加的组件类型，该参数应对应集成模型的。
         * @param tgtCompCls     待添加的组件分类，应与引擎约定的分类相同，如运动组件...etc。
         * @brief 为指定平台类型添加集成模型组件
         * @retval char* 返回的结果json，参考\ref ResultJson 。当目标模型需在想定编辑工具中编辑时，返回消息非空。data中为组件实例的json信息。
         */
        Pointer AddIntergrateComponent(String DBRoot, String dbJsonFilePath, String tgtPlatType, String tgtPlatPath, String tgtCompName, String tgtCompType, String tgtCompCls);

        /**
         * @param dbRoot            模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param compDependJsonObj 平台挂载的组件示例名到其依赖的包含文件的map；如{"comm":"1.txt","wpn":"2.txt"}
         * @param tgtPlatType       添加组件的平台\em 类型。
         * @param tgtPlatPath       待编辑平台所在文件，该文件可不在DBRoot下。
         * @param tgtCompName       待添加的组件名。
         * @return
         * @brief 移除指定平台类型下的目标组件。
         * @warning 对匿名组件如mover、fuel而言，tgtCompName应为mover、fuel。
         */
        Pointer DelComponent(String dbRoot,
                             String compDependJsonObj,
                             String tgtPlatType, String tgtPlatPath,
                             String tgtCompName);


        /**
         * 删除模型（平台模型、组件模型）
         *
         * @param DBRoot    模型库目录
         * @param entryPath setup文件位置
         * @param modelType 模型类型
         * @return
         */
        Pointer DelModelType(String DBRoot, String entryPath, String modelType);

        /**
         * 删除平台类型集成模型组件的接口
         *
         * @param DBRoot            模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param compDependJsonObj 平台挂载的组件示例名到其依赖的包含文件的map；如{"comm":"1.txt","wpn":"2.txt"}
         * @param tgtPlatType       删除组件的平台\em 类型。
         * @param tgtPlatPath       待编辑平台所在文件，该文件可不在DBRoot下。
         * @param tgtCompName       待删除的组件名。
         * @brief 当前实现下，集成模型的删除与普通组件的删除无异。考虑未来可能的定制修改，此处保留接口。
         * @warning 对匿名组件如mover、fuel而言，tgtCompName应为mover、fuel。
         * @retval char* 返回的结果json，参考\ref ResultJson 。
         * @todo 对应移除相关的internal link
         */
        Pointer DelIntergrateComponent(String DBRoot, String compDependJsonObj, String tgtPlatType, String tgtPlatPath, String tgtCompName);

        /**
         * 添加内部链接
         *
         * @param dbRoot      模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param tgtPlatType 目标平台\em 类型。
         * @param tgtPlatPath 待编辑平台所在文件，该文件可不在DBRoot下。
         * @param srcCompName 发送组件名,脚本命令会添加在该组件脚本块中。
         * @param tgtCompName 接收组件名。
         * @return
         * @warning 内部链接仅适用于sensor、comm和processor间。
         */
        Pointer AddInternalLink(String dbRoot,
                                String tgtPlatType, String tgtPlatPath,
                                String srcCompName, String tgtCompName);

        /**
         * 删除内部链接
         *
         * @param dbRoot      模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param tgtPlatType 目标平台\em 类型。
         * @param tgtPlatPath 待编辑平台所在文件，该文件可不在DBRoot下。
         * @param srcCompName 发送组件名,脚本命令删除会发生在该组件脚本块中。
         * @param tgtCompName 接收组件名。
         * @return
         */
        Pointer DelInternalLink(String dbRoot,
                                String tgtPlatType, String tgtPlatPath,
                                String srcCompName, String tgtCompName);

        /**
         * 新建组件模型
         *
         * @param modelName   名称
         * @param modelType   EWX分类体系中的字符串，如  实体模型.平台组件模型.运动组件.简易飞行组件
         * @param resFilePath 输出的文件路径
         * @return
         * @brief 根据模型的分类体系及名字来新建组件模型到指定文件目录下
         */
        Pointer NewModel(String modelName, String modelType, String resFilePath);

        /**
         * 复制模型
         *
         * @param dbRoot       模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param entryFile    入口文件
         * @param srcModelName 模型名称
         * @param newModelName 新模型名称
         * @param newFileName  新文件名称
         * @param parentType   模型父类型
         * @param srcFilePath  原文件路径（相对路径）
         * @return
         * @brief 复制模型
         */
        Pointer ModelCopy(String dbRoot, String entryFile, String srcModelName,
                          String newModelName, String newFileName,
                          String parentType, String srcFilePath);

        /**
         * 新建平台模型
         *
         * @param platName    平台名称
         * @param resFilePath 输出的文件路径
         * @brief
         * @retval char* 返回的结果json，结构参考\ref ResultJson 。
         */
        Pointer NewPlatform(String platName, String resFilePath);

        /**
         * 新建集成模型
         *
         * @param modelName     名称
         * @param modelBaseType 模型的父类名, 因为对于集成模型而言，无法直接根据modelType获取到其类型名。
         * @param modelCls      分类体系中的字符串，需包含关键词， 如 传感器组件/处理器组件/平台模型等
         * @param resFilePath   输出的文件路径
         * @brief 仅进行简单字符拼接，不考虑新模型的基础参数问题。主要用于集成模型
         * @warning 不保证新建模型的可用性！直接引用此方法返回的模型可能导致仿真无法通过初始化。具体逻辑取决于集成模型！
         * @retval char* 返回的结果json，参考\ref ResultJson 。
         */
        Pointer NewModelBlank(String modelName, String modelBaseType, String modelCls, String resFilePath);


        /**
         * 编辑平台\em 类型 自身及其组件参数
         *
         * @param dbRoot        模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param tgtPlatType   待编辑的目标平台\em 类型。
         * @param tgtPlatPath   待编辑的目标平台文件路径，在编辑时，服务端应将该文件做单独的拷贝。
         * @param tgtCompName   目标组件实例名。对于\em 匿名组件 ，应当使用默认名字如mover、fuel。对于平台本身的参数，此参数为空。
         * @param tgtParamName  目标参数名
         * @param tgtParamVal   目标参数的值
         * @param tgtParamLevel 目标参数的所属层级，用于处理多个同名参数的情况，如收发机的共有参数
         * @brief 适用于 "参数命令 - 参数值"形式的简单参数，最终编辑的脚本结果为 "\ref tgtParamName \ref tgtParamVal "的形式。
         * @warning 不保证非"参数命令 - 参数值"形式的编辑结果
         * @todo 利用\ref tgtParamLevel 对模型的层级进行区分编辑
         * @retval char* 返回的结果json，参考\ref ResultJson 。
         */
        Pointer PlatParamEdit(String dbRoot,
                              String tgtPlatType, String tgtPlatPath,
                              String tgtCompName,
                              String tgtParamName, String tgtParamVal, String tgtParamLevel);

        /**
         * 编辑平台\em 实例 自身及其组件参数
         *
         * @brief 细节同 \ref ModelManager::PlatParamEdit() , 区别在于此处输入的平台名为\em 实例名
         */
        int PlatEntityParamEdit(
                String DBRoot,
                String tgtPlatName,
                String tgtPlatPath,
                String tgtCompName,
                String tgtParamName,
                String tgtParamVal,
                String tgtParamLevel
        );

        /**
         * 编辑组件\em 类型 的参数
         *
         * @param DBRoot        模型库地址，用于查找组件模型的脚本，避免拷贝。
         * @param tgtCompPath   待编辑的目标组件文件路径，在编辑时，服务端会将该文件做单独的拷贝。
         * @param tgtCompType   待编辑的目标组件类型。
         * @param tgtParamName  目标参数名
         * @param tgtParamVal   目标参数的值
         * @param tgtParamLevel 目标参数的所属层级，用于处理多个同名参数的情况，如收发机的共有参数
         * @brief 适用于 "参数命令 - 参数值"形式的简单参数，最终编辑的脚本结果为 "\ref tgtParamName \ref tgtParamVal "的形式。
         * @warning 不保证非"参数命令 - 参数值"形式的编辑结果
         * @retval char* 返回的结果json，参考\ref ResultJson 。
         */
        Pointer CompParamEdit(String DBRoot, String tgtCompPath, String tgtCompType, String tgtParamName, String tgtParamVal, String tgtParamLevel);

        /**
         * 编辑模型的名称
         *
         * @param DBRoot       模型库地址，用于查找模型的脚本，避免拷贝。
         * @param entryFile    入口文件，编辑的文件限定在入口文件会加载的文件内。
         * @param srcModelName 原始的模型名字
         * @param desModelName
         * @brief 使用\em 简单正则匹配 去修改现有模型的名称。
         * @warning \li 当前实现并不同步编辑相关文件名。
         * \li 只会编辑启动文件包含在内的文件。
         * \li 可能存在非预期的编辑。如脚本或注释中符合正则匹配的内容。
         * @bug 当实例名与类型名重名时会出现bug。
         * @retval char* 返回的结果json，参考\ref ResultJson 。
         */
        Pointer ModelNameEditSimple(String DBRoot, String entryFile, String srcModelName, String desModelName);

        /**
         * 编辑目标特性参数，仅能编辑非复杂的参数（无多state|band|frequencys/使用constant）
         *
         * @param DBRoot     模型库地址，用于查找模型的脚本，避免拷贝。
         * @param tgtPath    目标模型所在文件。
         * @param tgtSigType 目标特性类型，如 "radarSignature"。
         * @param tgtSigName 目标模型名字。
         * @param jsonData   目标参数的json。
         *                   对于非声学特性模型：
         *                   {"tgtVal": 1.0, "tgtUnit": "dbsm"}
         *                   对于声学特性模型：
         *                   [{"freq": 1.0, "freqUnit":"hz", "noisePressure":"100", "noisePressureUnit": dB_20uPa}, {...}]
         * @warning 此函数为临时开发，仅支持最简单的costant情况。
         * @brief 使用\em 简单正则匹配 去修改目标特性参数。校验错误后会恢复原始文件。
         * @retval char* 返回的结果json，参考\ref ResultJson 。
         */
        Pointer EditSigInfo(String DBRoot, String tgtPath, String tgtSigType, String tgtSigName, String jsonData);
    }

    public static void main(String[] args) throws IOException {
        //        PlatformComponentOperUtil.addModel("中文234", "实体模型.平台组件模型.运动组件.简易飞行组件", "D:\\workspace_lhr\\ModelLibrary\\model_output_new2\\2222.txt");

//        String dbRoot = "D:\\workspace_lhr\\ModelLibrary\\model_output_new2";
//        String setupTxt = Paths.get(dbRoot, "setup.txt").toAbsolutePath().toString();
//        String srcModelName = "中文123";
//        String targetModelName = "123";
//        PlatformComponentOperUtil.modelNameEditSimple(dbRoot, setupTxt, srcModelName, targetModelName);

        new PlatformComponentOperUtil().init();
        new ModelManagerCoreUtil().init();
        PlatformComponentOperUtil.addModel("中文1", "实体模型.平台模型.空中平台", "D:\\workspace_lhr\\ModelLibrary\\model_output_new2\\中文.txt");

//        String dbRoot = "D:\\workspace_lhr\\tmp\\vire_model_lj";
//        // component -> comm: AN_ARC-158, 只包含基本的paraModule信息, 其他信息不需要
//        // HAISA-2K
////        String dbJsonFilePath = "C:\\Users\\zhangqi\\AppData\\Roaming\\JetBrains\\IntelliJIdea2022.2\\scratches\\tmp2.json";
//        String dbJsonFilePath = "D:\\workspace_lhr\\tmp\\ohyes.json";
////        String tgtPlatType = "WSF_PLATFORM";
//        String tgtPlatType = "F-35A";
////        String tgtPlatPath = "D:\\workspace_lhr\\tmp\\vire_model_lj\\platforms\\idf.txt";
//        String tgtPlatPath = "test\\f35.txt";
//        String tgtComponentName = "haisa-2k1";
//        String tgtComponentType = "HAISA-2K";
//
//        System.out.println("调用开始");
//        PlatformComponentOperUtil.addComponent(dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtComponentName, tgtComponentType);

        //
//        PlatformComponentOperUtil.delComponent(dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtComponentName);
//        editComponentSelfParam();

    }


    private static void editPlatComponentParam() {
        String dbRoot = "D:\\workspace_lhr\\tmp\\LJ_model_export_9.13";
        String tgtPlatPath = "D:\\workspace_lhr\\tmp\\111.txt";
        String tgtPlatType = "111";
        String tgtComponentName = "wsf_radar_sensor-0";

        String tgtComponentPath = "D:\\workspace_lhr\\tmp\\an_apg-81.txt";
        String tgtComponentType = "AN_APG-81";
        // 不传值代表修改平台本身的参数
        String tgtParamName = "DetectorLawValue";
        String tgtParamVal = "linear";
        String tgtParamLevel = "";

        PlatformComponentOperUtil.editComponentParam("xxx", dbRoot, tgtPlatType, tgtPlatPath, tgtComponentName, tgtParamName, tgtParamVal, tgtParamLevel);
        System.out.println("成功");

    }

    private static void editComponentSelfParam() {
        String dbRoot = "D:\\workspace_lhr\\tmp\\LJ_model_export_9.13";
        String tgtComponentPath = "D:\\workspace_lhr\\tmp\\an_apg-81.txt";
        String tgtComponentType = "AN_APG-81";
        // 不传值代表修改平台本身的参数
        String tgtParamName = "automaticRecoveryTime";
        String tgtParamVal = "100 s";
        String tgtParamLevel = "automaticRecoveryTime";

        PlatformComponentOperUtil.editComponentSelfParam("xxx", dbRoot, tgtComponentPath, tgtComponentType, tgtParamName, tgtParamVal, tgtParamLevel);
        System.out.println("成功");

    }
}
