package com.vire.code.scenario.scenario.rmi;

import cn.hutool.core.io.FileUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;


@LoadLib(libName = "scenario_server", logTime = true, syncLib = true)
public interface IScenarioNative extends RemoteLibrary {

    /**
     * 默认方法初始化使用
     */
    default void InitLib(String ewxBinPath) {
        String absolutePath = new File(ewxBinPath).getAbsolutePath();
        //初始化前，写入文件到bin目录
        File file = new File(absolutePath, "ini.txt");
        if (!file.exists()) {
            FileUtil.writeString("end_time 1 s", file, StandardCharsets.UTF_8);
        }
        System.out.println("想定初始化");
        String init = this.Init(absolutePath);
        System.out.println("想定初始化完成：" + init);
    }

    /*---------------------------初始化-----------------------------*/
    @ScenarioEditor(sync = true)
    String Init(String ewxBinPath);

    /*--------------------------想定-----------------------------*/

    /**
     * 打开想定
     */
    @ScenarioEditor(sync = true)
    String SetWorkPath(int scenarioId, String scenarioName, String scenarioPath);

    /**
     * 内存中删除场景
     */
    @ScenarioEditor(removeNativeCache = true)
    String RemoveScenario(int scenarioId);



    /*--------------------------工程文件-----------------------------*/

    /**
     * 获取场景工程目录
     */
    String GetDirTreeStruct(int scenarioId);


    /**
     * 根据文件路径获取场景文件内容
     */
    String GetFilePath(int scenarioId, String filePath);

    /**
     * 根据文件路径修改文件内容
     */
    String EditFile(int scenarioId, String filePath, String fileData);

    /**
     * 修改文件文件夹操作
     */
    String ChangeDirOrFile(int scenarioId, int option, String fileName, String newFileName);


    /**
     * txt转XML
     *
     * @param projectPath
     * @param DesPath     该参数无效，在projectPath目录直接替换的
     */
    String ExportXmlFile2(String projectPath, String DesPath);

    String ImportXmlFile2(String projectPath, String DesPath);

    String ExportCsvFile2(String startFilePath);

    String ImportCsvFile2(String aStartFilePath, String DesPath);

    String ExportDocFile2(String startFilePath);

    String ImportDocFile2(String aStartFilePath, String DesPath);

    /*--------------------------平台-----------------------------*/

    /**
     * 获取场景中的平台列表
     */
    String GetPlatforms(int scenarioId);

    /**
     * 获取场景中的平台列表
     */
    String  EditChoosePlatformWeapon(int scenarioId,String params);

    /**
     * 获取可被分配路径的平台名字列表
     */
    String GetPlatsWithMover(int scenarioId);

    /**
     * 获取场景中的平台列表
     */
    String GetSinglePlatform(int scenarioId, String platformName);

    /**
     * 添加平台
     */
    String AddPlatform(int scenarioId, String newPlatInfo);

    /**
     * 批量添加平台
     */
    String AddMultiPlatform(int scenarioId, String newPlatInfo);

    /**
     * 复制平台
     */
    String CopyPlatform(int scenarioId, String aPlatName, String aPlatType);

    /**
     * 获取平台组件信息
     */
    String GetPlatformWithComponent(int scenarioId, String platformName);


    /**
     * 删除平台
     */
    String DeletePlatform(int scenarioId, String platformName);

    String DeleteMultiPlatform(int scenarioId, String data);

    /**
     * 修改平台参数
     */
    String EditPlatform(int scenarioId, String platName, String paramName, String value);

//    /**
//     * 修改平台组件参数(脚本变量除外)
//     */
//    String EditPlatComponent(int scenarioId, String platName, String componentName, String componentType, String paramName, String value);

    /**
     * 批量修改平台组件参数(脚本变量除外)
     */
    String EditPlatComponent(int scenarioId, String platName, String params);

    /**
     * 修改平台组件参数(脚本变量)
     */
    String EditComponent(int scenarioId, String platformName, String componentName, String paramName, String value);

    /**
     * 平台组件管理
     */
    String GetPlatComponentManagerInfo(int scenarioId, String platName);

    /**
     * 平台类型组件管理
     */
    String GetPlatTypeComponentManagerInfo(int scenarioId, String platTypeName);

    /**
     * 平台组件管理，获取组件类型列表
     */
    String GetManagerCompntTypeList(int scenarioId, String platName);

    /**
     * 平台组件管理，获取平台或类型父类型
     */
    String GetPlatOrTypeParents(int scenarioId, String json);

    /**
     * 平台组件管理，设置平台或平台类型的相关属性
     */
    String SetPlatOrTypeAttr(int scenarioId, String json);

    /**
     * 兵力部署传感器探测罩所需数据接口
     */
    String GetPlatSensorParam(int scenarioId, String namesJson);

    /**
     * 兵力部署传感器探测罩所需数据接口(获取所有平台)
     */
    String GetAllPlatSensorParam(int scenarioId);

    /**
     * 获取平台传感器数据
     */
    String GetPlatSensorDetectScopeParam(int scenarioId, String platformName);

    /*--------------------------平台类型-----------------------------*/

    /**
     * 获取场景中的平台模型列表
     */
    String GetPlatformTypes(int scenarioId);

    /**
     * 获取平台类型组件参数
     */
    String GetPlatformTypeWithComponent(int scenarioId, String platTypeName);

    /**
     * 修改平台类型组件参数
     */
    String EditPlatTypeComponent(int scenarioId, String platType, String componentName, String paramName, String value);

    /**
     * 为平台或平台类型添加组件
     */
    String AddPlatOrTypeComponent(int scenarioId, String jsonStr);

    /**
     * 为平台或平台类型添加组件
     */
    String DeletePlatOrTypeComponent(int scenarioId, String jsonStr);


    /**
     * 为平台或平台类型添加组件
     */
    String EditPlatOrTypeComponent(int scenarioId, String jsonStr);

    /**
     * Edits component parameters with nested parameter-level support.
     */
    String EditPlatOrTypeComponent417(int scenarioId, String jsonStr);

    /**
     * 修改平台类型参数
     */
    String EditPlatformType(int scenarioId, String aPlatTypeName, String aParaName, String aParaValue);

    /*--------------------------全局组件-----------------------------*/

    /**
     * 获取组件类型列表
     */
    String GetGlobalComponent(int scenarioId);

    /**
     * 获取组件模型参数
     */
    String GetGlobalComponentData(int scenarioId, String componentType, String componentPath);

    /**
     * 修改平台类型组件参数
     */
    String EditGlobalComponent(int scenarioId, String componentName, String paramName, String value);

    /*--------------------------路径-----------------------------*/

    /**
     * 新建路径
     */
    String AddRoute(int scenarioId, String routeInfo);

    /**
     * 修改路径
     */
    String EditRoute(int scenarioId, String routeInfo);

    /**
     * 删除全局路径
     */
    String DeleteRoute(int scenarioId, String routeName);

    /**
     * 删除平台路径
     */
    String DeletePlatRoute(int scenarioId, String platformName);

//        /**
//         * 路径分配
//         */
//        String AsignRoute(int scenarioId, String routeName, String platformName);
//
//        /**
//         * 取消分配路径
//         */
//        String Dedistribute(int scenarioId, String platformName, String routeName);

    /**
     * 获取全局路径
     */
    String GetRouteInfo(int scenarioId);

    /*--------------------------区域-----------------------------*/

    /**
     * 获取全局区域信息
     */
    String GetGlobalZoneInfo(int scenarioId);

    /**
     * 获取所有平台区域信息
     */
    String GetLocalZoneInfo(int scenarioId);

    String AddZone(int scenarioId, String data);

    String AddMultiZone(int scenarioId, String data);

    String EditZone(int scenarioId, String data);

    String DeleteZone(int scenarioId, String platformName, String zoneName);

    String DeleteMultiZone(int scenarioId, String data);

    /*--------------------------场景参数-----------------------------*/

    /**
     * 设置场景参数(废弃)
     */
    String SetScenarioData(int scenarioId, String data);

    /**
     * 获取场景参数(废弃)
     */
    String GetScenarioData(int scenarioId);

    /**
     * 获取场景参数
     */
    String GetSimParamSetting(int scenarioId);

    /**
     * 获取场景参数
     */
    String SetSimParamSetting(int scenarioId, String jsonStr);

    /*--------------------------指挥链-----------------------------*/

    /**
     * 获取指挥链信息
     */
    String GetCommandChain(int scenarioId);

    /**
     * 修改指挥链信息
     */
    String ModifyCommdChain(int scenarioId, String aRelationList);

    /*--------------------------多样本实验-----------------------------*/

    /**
     * 获取多样本可变参数
     */
    String GetMulitSampleParam(int scenarioId);

    /**
     * 获取想定参数
     * */
    String GetMulitSampleScenarioParam(int scenarioId);

    /**
     * 编辑大样本参数
     */
    String SetMulitSampleParam(String startupFileFullPath, String jsonStr);

    /*--------------------------行为树-----------------------------*/

    @Deprecated
    String AddProcessorLC(int scenarioId, String data);

    /**
     * 新增任务分配(最新版)
     * @param scenarioId 想定 ID
     * @param data 数据
     * @return 返回值
     */
    String AddTask(int scenarioId,String data);

    /**
     * 获取平台的行为树列表
     *
     * @param scenario_id
     * @return
     */
    String GetPlatsBehaviorTreeLC(int scenario_id);

    /**
     * 获取平台指定的行为树详情
     *
     * @param scenario_id
     * @param platformName
     * @param aProcName
     * @return
     */
    String GetSinglePlatBTreeEditLC(int scenario_id, String platformName, String aProcName);

    /**
     * 编辑平添的行为树时间
     *
     * @param aScenarioId
     * @param aJsonStr
     * @return
     */
    String EditPlatsBehaviorTreeLC(int aScenarioId, String aJsonStr);

    /**
     * 更新平台的行为树[节点变量值]
     *
     * @param aScenarioId
     * @param aJsonStr
     * @return
     */
    String EditBehaviorTreeLC(int aScenarioId, String aJsonStr);

    /**
     * 编辑任务分配
     * @param scenarioId
     * @param data
     * @return
     */
    String  EditTaskParam(int scenarioId,String data);

    String DeleteProcessorLC(int scenarioId, String platName, String procName);

    /**
     * 获取平台行为树
     */
    String GetPlatsBehaviorTree(int scenarioId);

    /**
     * 获取所有行为节点及参数
     */
    String GetBehaviorNodesParam(int scenarioId);

    /**
     * 编辑行为节点参数
     */
    String EditBehaviorNodeScript(int scenarioId, String paramJson);


    /**
     * 编辑行为节点参数(LC)
     */
    String EditBehaviorNodeScriptLC(int scenarioId, String paramJson);

    /**
     * 编辑平台的行为树
     */
    String EditSinglePlatBehaviorTree(int scenarioId, String paramJson);

    /**
     * 获取行为库数据
     */
    String GetBehaviorLibData(int scenarioId);

    /**
     * 编辑脚本中的全局行为树
     */
    String EditGlobalBTree(int scenarioId, String jsonStr);

    /**
     * 给平台添加行为树（处理器）
     */
    String AddProcessor(int scenarioId, String platName, String procName, String procTypeName);

    /**
     * 给平台删除行为树（处理器）
     */
    String DeleteProcessor(int scenarioId, String platName, String procName);

    String GetPlatBNodeParam(int aScenarioId, String aPlatName, String aProcName, String aNodeName);

    /*-------------------------事件输出-----------------------------*/

    /**
     * 获取事件列表
     */
    String GetEventList(int scenarioId, String filePath);


    /**
     * 事件输出设置
     */
    String SetEventItem(int scenarioId, String jsonStr);

    /**
     * 获取事件输出设置列表
     */
    String GetEventSetting(int scenarioId, String filePath);


    /*-------------------------环境参数-----------------------------*/

    /**
     * 获取环境参数设置
     */
    String GetEnvironmentParam(int scenarioId);
    String GetEnvironmentParam_SpritClass(int scenarioId);

    /**
     * 环境参数设置
     */
    String SetEnvironmentParam(int scenarioId, String jsonStr);
    String SetEnvironmentParam_SpritClass(int scenarioId, String jsonStr);

    /**
     * 地形配置
     */
    String AddTerrain(int aScenarioId, String aJsonStr, int aTerrainLevel);


    /*-------------------------内外部链接通信编辑-----------------------------*/

    /**
     * 内部链接获取
     */
    String GetPlatInternalLink(int scenarioId, String jsonStr);

    /**
     * 内部链接编辑-平台实例
     */
    String EditPlatInsInternalLink(int scenarioId, String jsonStr);

    /**
     * 内部链接编辑-平台类型
     */
    String EditPlatTypeInternalLink(int scenarioId, String jsonStr);


    /**
     * 外部链接获取-平台
     */
    String GetPlatExternalLink(int nativeId, String jsonStr);

    /**
     * 外部链接编辑-平台类型
     */
    String EditPlatExternalLink(int scenarioId, String jsonStr);

    /*-------------------------通信网络编辑-----------------------------*/

    /**
     * 获取通信网络配置
     */
    String GetCommNetConfig(int scenarioId);

    /**
     * 添加通信网络
     */
    String AddNetwork(int scenarioId, String jsonStr);

    /**
     * 删除通信网络
     */
    String DeleteNetwork(int scenarioId, String jsonStr);

    /**
     * 添加通信网络设备
     */
    String AddCommDevice(int scenarioId, String jsonStr);

    /**
     * 删除通信网络设备
     */
    String DeleteCommDevice(int scenarioId, String platName, String commName, String networkName);

    /**
     * 删除通信设备中的组网
     */
    String DeleteCommNetwork(int nativeId, String platName, String commName, String network);

    /*-------------------------脚本编辑接口-----------------------------*/

    /**
     * 语法高亮获取
     */
    String GetHighlightInfo(int nativeId, String jsonStr);

    /**
     * 转到定义
     */
    String GoToDefinitions(int nativeId, String jsonStr);

    /**
     * 转到平台
     */
    String GoToPlatform(int nativeId, String jsonStr);

    /**
     * 转到类型
     */
    String GoToType(int nativeId, String jsonStr);


    /*-------------------------电磁分析相关接口-----------------------------*/

    /**
     * 获取想定所有平台的发射机
     */
    String GetScenarioXmtrParameters(int nativeId, boolean hasXmtr);

    /**
     * 获取辐射源轨迹接口, 按照仿真时长和仿真间隔进行快速仿真和采样，提供所有发射机接收机在每个时刻的位置姿态。
     * 参数hasRcvr表示是否要采集接收器，interval表示间隔，比如2.0表示每隔两秒采集一次。
     */
    String GetScenarioXmtrPosWithTimelineList(int nativeId, boolean hasRcvr, double interval, String platformListJson);

    String GetRadarOrJamCoverList(int nativeId);

    String GetPowerCoverageMap(int nativeId, String jsonStr);

    String GetEventCSVItem(int nativeId);

    String SetEventCSVItem(int nativeId, String jsonStr);

    String GetAerItem(int nativeId);

    String SetAerItem(int nativeId, String jsonStr);

    /**
     * 往启动文件插入 XIO 代码
     * @param scenarioId 想定 ID
     * @return 返回结果
     */
    String InsertTempXIOInfo(int scenarioId,String rootPath,String startupFile);

    /**
     * 删除启动文件 XIO 代码
     * @param scenarioId 想定 ID
     * @return 返回结果
     */
    String DeleteTempXIOInfo(int scenarioId,String rootPath,String startupFile);

    /**
     * 获取蒙特卡路参数
     * @param scenarioId 想定ID
     * @return 蒙特卡路参数
     */
    String GetMonteCarloParams(int scenarioId);

    /**
     * 设置蒙特卡路参数
     * @param scenarioId 想定 ID
     * @return 蒙特卡路参数
     */
    String SetMonteCarloParams(int scenarioId,String dataJSON);

}
