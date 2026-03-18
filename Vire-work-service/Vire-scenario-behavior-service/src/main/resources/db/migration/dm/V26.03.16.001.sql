create table "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"
(
    "ID" BIGINT identity(1, 1) not null ,
    "BEHAVIOR_ID" BIGINT,
    "NODE_NAME" VARCHAR(50),
    "NODE_NAME_CN" VARCHAR(50),
    "NODE_TYPE" VARCHAR(50),
    "PARENT_ID" BIGINT,
    "SORT" INTEGER,
    "VARIABLES" TEXT,
    "SCRIPT" TEXT,
    primary key("ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

comment on table "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK" is '行为与节点关联表';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."ID" is 'ID';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."BEHAVIOR_ID" is '行为ID';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."NODE_NAME" is '节点名称(脚本名)';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."NODE_NAME_CN" is '节点名称(中文)';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."NODE_TYPE" is '节点类型';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."PARENT_ID" is '父ID';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."SORT" is '排序';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."VARIABLES" is '变量';

comment on column "EWX_CLOUD_SCENARIO_BEHAVIOR_XK"."BEHAVIOR_NODE_LINK"."SCRIPT" is '原始脚本';

