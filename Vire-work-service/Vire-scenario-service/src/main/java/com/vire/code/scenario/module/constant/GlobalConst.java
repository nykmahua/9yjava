package com.vire.code.scenario.module.constant;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:45
 */
public interface GlobalConst {

    String MODEL_LIBRARY_BUCKET = "model-library";
    String MODEL_RESOURCE_BUCKET = "model-resource";

    Integer RESOURCE_TYPE_3D = 1;
    Integer RESOURCE_TYPE_2D = 2;
    /**
     * 模型库导入蓝军sheet名称
     */
    String IMPORT_LIBRARY_SHEET_NAME_LJ = "LJ模型库状态管理";
    /**
     * 模型库导入红军sheet名称
     */
    String IMPORT_LIBRARY_SHEET_NAME_HJ = "HJ模型库状态管理";

    /**
     * 平台模型类型
     */
    Integer MODEL_TYPE_PLATFORM = 1;
    /**
     * 组件平台类型
     */
    Integer MODEL_TYPE_COMPONENT = 2;

    String INTEGRATION_DIR_PATH = "integration";
    String INTEGRATION_DLL_PATH = "integration/dll";
    String INTEGRATION_PLATFORM_PATH = "integration/platforms";
    String INTEGRATION_COMPONENT_PATH = "integration/components";

    String SYSTEM_FILE_PATH = "system.yaml";
    String DESCRIPTION_FILE_PATH = "platform-description.xlsx";

    String DEFAULT_PLATFORM_ENGINE = "实体模型.平台模型";

    String DEFAULT_OTHER_PLATFORM_ENGINE = "实体模型.平台模型.其他";
    String DEFAULT_OTHER_PLATFORM_CATEGORY = "其他";

}
