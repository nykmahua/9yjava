package com.vire.code.scenario.scenario.consts;

/**
 * @author vire
 * @description: 全局常量值
 * @date : 2022/4/14  17:06
 * @Company: vire
 */
public interface Constants {

    /**
     * 模型参数表，平台参数
     */
    String MODULE_PARAM_PLATFORM = "platform";

    /**
     * 想定文件存储bucket
     */
    String SCENARIO_FILE_BUCKET = "scenario-file";

    /**
     * 想定封面存储bucket
     */
    String SCENARIO_COVER_BUCKET = "scenario-image";

    /**
     * 文献封面存储bucket
     */
    String LITERATURE_COVER_BUCKET = "literature-image";


    /**
     * 回放文件
     */
    String REPLAY_FILE_BUCKET = "replay-file";

    String REVIEWER_OUTER_FILE = "reviewer-outer-file";

    /**
     * 想定运行后的回放文件, 自动上传
     */
    Integer REPLAY_FILE_SCENARIO = 1;
    /**
     * 其他来源的回放文件, 手动上传
     */
    Integer REPLAY_FILE_OTHER = 2;


    /**
     * 想定库
     */
    Integer IS_CASE_NO = 0;
    /**
     * 案例库
     */
    Integer IS_CASE_YES = 1;

    /**
     * 想定中，大样本输出的参数文件夹
     */
    String SCENARIO_MULTI_SIMPLE_DIR_NAME = "_experiment_";

    /**
     * 想定中，指标采集脚本文件夹
     */
    String SCENARIO_METRICS_DIR_NAME = "_metrics_";

    /**
     * 想定中，包含模型库的文件
     */
    String SCENARIO_LINK_LIB_DIR_NAME = "include_lib_generated.txt";

    /**
     * 想定宏参数，默认类型
     */
    String MACRO_VALUE_TYPE = "double";

    /**
     * 想定rst文件中标签分隔符
     */
    String SCENARIO_RST_TAG_SPLIT = "[,，、 |]";

    /**
     * 想定编辑id
     */
    String SCENARIO_EDIT_ID = "scenarioEditId";

    /**
     * rmi编辑服务名
     */
    String SCENARIO_EDITOR_SERVICE_NAME = "scenario-editor";
}
