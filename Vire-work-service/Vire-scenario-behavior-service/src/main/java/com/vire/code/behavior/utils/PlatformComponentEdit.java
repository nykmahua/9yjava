package com.vire.code.behavior.utils;

import com.sun.jna.Library;

/**
 * 调取C++的API的接口
 */
public interface PlatformComponentEdit extends Library {



    /**
     * 测试函数 返回字符串
     *
     * @param s
     * @return
     */
    String TEST_DLL(String s);

    /**
     * 测试函数，返回版本
     *
     * @return
     */
    String GET_VERSION();


    /**
     * 添加组件
     *
     * @param DBRoot         数据库路径，用于加载依赖文件信息。                                比如："D:\\Hzq\\EWX_project\\EwxModule"
     * @param dbJsonFilePath 为包含组件基本信息的JSON文件目录                         比如："D:\\Hzq\\EWX_project\\moduleOutput\\res.json"
     * @param tgtPlatType    待编辑的目标平台类型。
     * @param tgtPlatPath    待编辑的目标平台文件路径，在编辑时，服务端会将该文件做单独的拷贝。 比如："D:\\Hzq\\EWX_project\\EwxModule\\platforms\\f35.txt"
     * @param tgtCompName    目标组件实例名，对于匿名组件，应当使用默认名字如mover、fuel,对于平台本身的参数，此参数为空
     * @param tgtCompType    待编辑的目标组件类型
     * @return
     */
    int AddComponent(String DBRoot, String dbJsonFilePath, String tgtPlatType, String tgtPlatPath, String tgtCompName, String tgtCompType);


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
    int DelComponent(String DBRoot, String dbJsonFilePath, String tgtPlatType, String tgtPlatPath, String tgtCompName);


    /**
     * 添加内部链接
     *
     * @param DBRoot      数据库路径，用于加载依赖文件信息。
     * @param tgtPlatType 待编辑的目标平台类型。
     * @param tgtPlatPath 待编辑的目标平台文件路径
     * @param srcCompName 源组件实例名
     * @param tgtCompName 目标组件实例名
     * @return
     */
    int AddInternalLink(String DBRoot, String tgtPlatType, String tgtPlatPath, String srcCompName, String tgtCompName);


    /**
     * 删除内部链接
     *
     * @param DBRoot      数据库路径，用于加载依赖文件信息。
     * @param tgtPlatType 待编辑的目标平台类型。
     * @param tgtPlatPath 待编辑的目标平台文件路径
     * @param srcCompName 源组件实例名
     * @param tgtCompName 目标组件实例名
     * @return
     */
    int DelInternalLink(String DBRoot, String tgtPlatType, String tgtPlatPath, String srcCompName, String tgtCompName);


    /**
     * 新建模型
     *
     * @param modelName   名称
     * @param modelType   EWX分类体系中的字符串，如  实体模型.平台组件模型.运动组件.简易飞行组件
     * @param paramFilePath 基础参数的文件路径
     * @param resFilePath 输出的文件路径
     * @return
     */
    int NewModel(String modelName, String modelType, String paramFilePath, String resFilePath);


    /**
     * 编辑平台模型及其组件参数
     *
     * @param DBRoot        数据库路径，用于加载依赖文件信息
     * @param tgtPlatType   待编辑的目标平台类型。
     * @param tgtPlatPath   待编辑的目标平台文件路径，在编辑时，服务端会将该文件做单独的拷贝。
     * @param tgtCompName   目标组件实例名，对于匿名组件，应当使用默认名字如mover、fuel,对于平台本身的参数，此参数为空
     * @param tgtParamName  目标参数名
     * @param tgtParamVal   目标参数的值，最终编辑的脚本内容为 "tgtParamName tgtParamVal"的形式
     * @param tgtParamLevel 目标参数的所属层级，用于处理多个同名参数的情况，如收发机的共有参数
     * @return
     */
    int PlatParamEdit(String DBRoot, String tgtPlatType, String tgtPlatPath, String tgtCompName, String tgtParamName, String tgtParamVal, String tgtParamLevel);


    /**
     * @param DBRoot        数据库路径，用于加载依赖文件信息
     * @param tgtPlatName
     * @param tgtPlatPath   待编辑的目标平台文件路径，在编辑时，服务端会将该文件做单独的拷贝。
     * @param tgtCompName   目标组件实例名，对于匿名组件，应当使用默认名字如mover、fuel,对于平台本身的参数，此参数为空
     * @param tgtParamName  目标参数名
     * @param tgtParamVal   目标参数的值，最终编辑的脚本内容为 "tgtParamName tgtParamVal"的形式
     * @param tgtParamLevel 目标参数的所属层级，用于处理多个同名参数的情况，如收发机的共有参数
     * @return
     */
    int PlatEntityParamEdit(String DBRoot, String tgtPlatName, String tgtPlatPath, String tgtCompName, String tgtParamName, String tgtParamVal, String tgtParamLevel);


    /**
     * @param DBRoot        数据库路径，用于加载依赖文件信息。
     * @param tgtCompPath   待编辑的目标组件文件路径，在编辑时，服务端会将该文件做单独的拷贝。
     * @param tgtCompType   待编辑的目标组件类型。
     * @param tgtParamName  目标参数名
     * @param tgtParamVal   目标参数的值，最终编辑的脚本内容为 "tgtParamName tgtParamVal"的形式
     * @param tgtParamLevel 目标参数的所属层级，用于处理多个同名参数的情况，如收发机的共有参数
     * @return
     */
    int CompParamEdit(String DBRoot, String tgtCompPath, String tgtCompType, String tgtParamName, String tgtParamVal, String tgtParamLevel);


    /**
     * 根据模型类型获取默认参数
     *
     * @param modelType EWX分类体系中的字符串，如  实体模型.平台组件模型.运动组件.简易飞行组件
     * @param destPath 输出的文件路径
     * @return
     */
    int ModelParam(String modelType, String destPath);

    /**
     * 加入组件（文本加入）
     * @param tarFilePath   模型文本路径
     * @param componentPath 组件相对路径
     * @param componentName 组件名称
     * @param componentTypeName 组件类型
     * @param componentBasicType 组件类型
     * @return 1 成功， -1异常
     */
    int AddComponentText(String tarFilePath, String componentPath,String componentName, String componentTypeName, String componentBasicType);
}