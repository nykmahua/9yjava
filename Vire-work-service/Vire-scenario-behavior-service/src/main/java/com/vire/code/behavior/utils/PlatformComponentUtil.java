package com.vire.code.behavior.utils;

import com.sun.jna.Native;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.file.Paths;


/**
 * 调取C++的接口的服务
 */
@Slf4j
@Component
public class PlatformComponentUtil {

    @Value("${model.import-tools-path}")
    private String modelToolPath;

    /**
     * 调取C++的接口
     */
    public PlatformComponentEdit PLATFORM_COMPONENT_EDIT_INSTANCE;

    @PostConstruct
    public void init() {
        try {
            boolean win = System.getProperty("os.name").toLowerCase().contains("win");
            Native.setProtected(true);
            if (win) {
                String dllPath = Paths.get(modelToolPath, "ParamEdit.dll").toAbsolutePath().toString();
                PLATFORM_COMPONENT_EDIT_INSTANCE = Native.load(dllPath, PlatformComponentEdit.class);
            }else {
                PLATFORM_COMPONENT_EDIT_INSTANCE = Native.load("ParamEdit", PlatformComponentEdit.class);
            }
        } catch (Throwable e) {
            log.error("路径为{}，初始化ParamEdit.dll文件失败{}", modelToolPath, e);
        }
    }

    /**
     * 平台模型编辑
     *
     * @param DBRoot
     * @param tgtPlatType
     * @param tgtPlatPath
     * @param tgtCompName
     * @param tgtParamName
     * @param tgtParamVal
     * @param tgtParamLevel
     * @return
     */
    public int PlatParamEdit(String DBRoot, String tgtPlatType, String tgtPlatPath, String tgtCompName, String tgtParamName, String tgtParamVal, String tgtParamLevel) {
        return PLATFORM_COMPONENT_EDIT_INSTANCE.PlatParamEdit(DBRoot, tgtPlatType, tgtPlatPath, tgtCompName, tgtParamName, tgtParamVal, tgtParamLevel);
    }


    /**
     * 添加组件
     *
     * @param DBRoot         数据库路径，用于加载依赖文件信息。                                比如："D:\\Hzq\\EWX_project\\EwxModule"
     * @param dbJsonFilePath 为包含组件基本信息的JSON文件目录                         比如："D:\\Hzq\\EWX_project\\moduleOutput\\res.json"
     * @param tgtPlatType    待编辑的目标平台类型。
     * @param tgtPlatPath    待编辑的目标平台文件路径，在编辑时，服务端会将该文件做单独的拷贝。 比如："D:\\Hzq\\EWX_project\\EwxModule\\platforms\\f35.txt"
     * @param tgtCompName    目标组件实例名，对于匿名组件，应当使用默认名字如mover、fuel,对于平台本身的参数，此参数为空
     * @return
     */
    public int DelComponent(String DBRoot, String dbJsonFilePath, String tgtPlatType, String tgtPlatPath, String tgtCompName) {
        return PLATFORM_COMPONENT_EDIT_INSTANCE.DelComponent(DBRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, tgtCompName);
    }

    /**
     * 新建模型
     *
     * @param modelName     名称
     * @param modelType     EWX分类体系中的字符串，如  实体模型.平台组件模型.运动组件.简易飞行组件
     * @param paramFilePath 基础参数的文件路径
     * @param resFilePath   输出的文件路径
     * @return
     */
    public int NewModel(String modelName, String modelType, String paramFilePath, String resFilePath) {
        return PLATFORM_COMPONENT_EDIT_INSTANCE.NewModel(modelName, modelType, paramFilePath, resFilePath);
    }


    /**
     * 根据模型类型获取默认参数
     *
     * @param modelType
     * @param destPath
     * @return
     */
    public int ModelParam(String modelType, String destPath) {
        return PLATFORM_COMPONENT_EDIT_INSTANCE.ModelParam(modelType, destPath);
    }

    /**
     * 增加模型参数
     *
     * @param modelType
     * @param destPath
     * @return
     */
    public int addComponent(String DBRoot, String dbJsonFilePath, String tgtPlatType, String tgtPlatPath, String modelType, String destPath) {
        return PLATFORM_COMPONENT_EDIT_INSTANCE.AddComponent(DBRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, modelType, destPath);
    }

    /**
     * 加入组件（文本加入）
     *
     * @param tarFilePath        模型文本路径
     * @param componentPath      组件相对路径
     * @param componentName      组件名称
     * @param componentTypeName  组件类型名称
     * @param componentBasicType 组件基础类型
     * @return 1 成功， -1异常
     */
    public int AddComponentText(String tarFilePath, String componentPath, String componentName, String componentTypeName, String componentBasicType) {
        return PLATFORM_COMPONENT_EDIT_INSTANCE.AddComponentText(tarFilePath, componentPath, componentName, componentTypeName, componentBasicType);
    }

}


