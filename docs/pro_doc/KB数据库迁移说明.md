# 人大金仓数据库迁移数据说明

### 安装人大金仓数据库，打开迁移工具窗口
![img.png](../images/img.png)

### 打开localhost:8080(迁移工具默认使用8080端口)
>-   http://IP:8080/
>- 默认用户：admin
>- 默认密码：123456&*  （登录之后自行修改密码）
### 源数据库信息配置，编辑完进行测试
![img.png](../images/img_1.png)

### 目标数据库信息配置，编辑完进行测试
![img.png](../images/img_2.png)

### 迁移任务管理中新建迁移任务
![img.png](../images/img_3.png)

### 新建之后，配置任务信息，保存并迁移
![img.png](../images/img_4.png)

### 数据迁移之后，在数据库中找到有tinyint的字段，更改为boolean类型。
### sxd_scenario_behaviour_state_actions_params,sxd_scenario_behaviour_strategy,sxd_scenario_behaviour_strategy_states,
### sxd_scenario_behaviour_strategy_states_condition,sxd_scenario_geoserver,ap_original_response_data,ms_dictionary
### wj_minio_file,xw_action_type_config,xw_behaviour_state_actions_params,xw_behaviour_strategy,xw_behaviour_strategy_states
### xw_behaviour_strategy_states_condition,xw_condition_categories_config,auth_account