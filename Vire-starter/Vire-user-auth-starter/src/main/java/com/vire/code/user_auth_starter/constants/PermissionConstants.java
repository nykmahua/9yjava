package com.vire.code.user_auth_starter.constants;

/**
 * @author liaojc
 * @date 2024/8/27 16:44
 */
public interface PermissionConstants {

    // 用户数据
    String USER_ADD = "USER_ADD";
    String USER_DEL = "USER_DEL";
    String USER_VIEW_PERMISSION = "USER_VIEW_PERMISSION";
    String USER_ASSIGN_PERMISSION = "USER_ASSIGN_PERMISSION";
    String USER_EDIT_BASE_INFO = "USER_EDIT_BASE_INFO";
    String USER_CHANGE_PASSWORD = "USER_CHANGE_PASSWORD";

    // 模型数据
    String MODEL_ADD = "MODEL_ADD";
    String MODEL_DOWNLOAD = "MODEL_DOWNLOAD";
    String MODEL_DEL = "MODEL_DEL";
    String MODEL_LIBRARY_RENAME = "MODEL_LIBRARY_RENAME";
    String MODEL_EDIT_COMPONENT = "MODEL_EDIT_COMPONENT";
    String MODEL_VIEW = "MODEL_VIEW";
    String MODEL_EDIT = "MODEL_EDIT";
    String MODEL_LIBRARY_RELEASE = "MODEL_LIBRARY_RELEASE"; // 模型库发布

    // 模型元数据
    String MODEL_META_DATA_UPLOAD = "MODEL_META_DATA_UPLOAD";
    String MODEL_META_DATA_DOWNLOAD = "MODEL_META_DATA_DOWNLOAD";
    String MODEL_META_DATA_EDIT = "MODEL_META_DATA_EDIT";

    // 参考文献
    String LITERATURE_UPLOAD = "LITERATURE_UPLOAD";
    String LITERATURE_DOWNLOAD = "LITERATURE_DOWNLOAD";
    String LITERATURE_VIEW = "LITERATURE_VIEW";
    String LITERATURE_DEL = "LITERATURE_DEL";

    // 案例库
    String CASE_GROUP_UPLOAD = "CASE_GROUP_UPLOAD";
    String CASE_GROUP_DOWNLOAD = "CASE_GROUP_DOWNLOAD";
    String CASE_GROUP_DEL = "CASE_GROUP_DEL";
    String CASE_GROUP_EDIT_BASE_INFO = "CASE_GROUP_EDIT_BASE_INFO";
    String CASE_GROUP_SCRIPT = "CASE_GROUP_SCRIPT";
    String CASE_GROUP_OPEN_IN_EDITOR = "CASE_GROUP_OPEN_IN_EDITOR";
    String CASE_GROUP_RUN = "CASE_GROUP_RUN";
    String CASE_GROUP_SAVE_AS = "CASE_GROUP_SAVE_AS";

    // 个人想定
    String PERSONAL_SCENARIO_UPLOAD = "PERSONAL_SCENARIO_UPLOAD";
    String PERSONAL_SCENARIO_DOWNLOAD = "PERSONAL_SCENARIO_DOWNLOAD";
    String PERSONAL_SCENARIO_DEL = "PERSONAL_SCENARIO_DEL";
    String PERSONAL_SCENARIO_EDIT_BASE_INFO = "PERSONAL_SCENARIO_EDIT_BASE_INFO";
    String PERSONAL_SCENARIO_SCRIPT = "PERSONAL_SCENARIO_SCRIPT";
    String PERSONAL_SCENARIO_RUN = "PERSONAL_SCENARIO_RUN";
    String PERSONAL_SCENARIO_SAVE_AS = "PERSONAL_SCENARIO_SAVE_AS";

    // 回放文件
    String REPLAY_FILE_UPLOAD = "REPLAY_FILE_UPLOAD";
    String REPLAY_FILE_DEL = "REPLAY_FILE_DEL";

    // 三维模型
    String THREE_DIMENSION_UPLOAD = "THREE_DIMENSION_UPLOAD";
    String THREE_DIMENSION_DOWNLOAD = "THREE_DIMENSION_DOWNLOAD";
    String THREE_DIMENSION_DEL = "THREE_DIMENSION_DEL";
    String THREE_DIMENSION_EDIT = "THREE_DIMENSION_EDIT";

    // 图片
    String TWO_DIMENSION_UPLOAD = "TWO_DIMENSION_UPLOAD";
    String TWO_DIMENSION_VIEW = "TWO_DIMENSION_VIEW";
    String TWO_DIMENSION_DOWNLOAD = "TWO_DIMENSION_DOWNLOAD";
    String TWO_DIMENSION_DEL = "TWO_DIMENSION_DEL";

    // 军标
    String SYMBOL_VIEW = "SYMBOL_VIEW";

    // 日志
    String LOG_VIEW = "LOG_VIEW";
    String LOG_DEL = "LOG_DEL";

    // 角色
    String ROLE_ADD = "ROLE_ADD";
    String ROLE_EDIT = "ROLE_EDIT";
    String ROLE_DEL = "ROLE_DEL";
    String ROLE_VIEW = "ROLE_VIEW";

    // 想定编辑工程管理器
    String SCENARIO_EDIT_MANAGER = "SCENARIO_EDIT_MANAGER";

    // 模型管理工具工程管理器
    String MODULE_MANAGER = "MODULE_MANAGER";

    // 任务管理
    String TASK_LIST = "task:list"; // 仿真运行任务/想定编辑任务
    String TASK_DEL = "task:del"; // 仿真运行任务/想定编辑任务删除
    String TASK_EXPERIMENT_LIST = "task:experiment:list"; // 大样本仿真运行任务列表
    String TASK_DETAIL = "task:detail";
    String TASK_EXPERIMENT_DEL = "task:experiment:del"; // 大样本仿真删除

    // 服务列表
    String SERVICE_LIST = "service:list";
    String SERVICE_CONTROL = "service:control";
    String SERVICE_PLUGIN = "service:plugin";
    String SERVICE_RESTART = "service:restart";

    // 集成模型管理
    String PLUGIN_ARTIFACT = "plugin:artifact:list";
    String PLUGIN_UPLOAD = "plugin:upload";

    // 仿真数据采集
    String DATA_COLLECT_SCHEME = "data:collect:scheme:list";
    String DATA_COLLECT_SCHEME_INFO = "data:collect:scheme:detail";

    // 回收站
    String RECYCLE = "recycle:list";
    String RECYCLE_CLEAR = "recycle:clear";
    String RECYCLE_RECOVER = "recycle:recover";

    // 全局配置
    String GLOBAL_CONFIG = "global:config:list";
    String GLOBAL_CONFIG_ADD = "global:config:add";


}
