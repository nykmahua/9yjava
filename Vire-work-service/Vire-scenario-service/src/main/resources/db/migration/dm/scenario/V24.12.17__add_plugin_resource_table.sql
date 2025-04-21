create table "SXD_PLUGIN_RESOURCE"
(
    "ID" BIGINT identity(1, 1) not null ,
    "FILE_ID" BIGINT not null ,
    "USER_ID" BIGINT not null ,
    "RESOURCE_NAME" VARCHAR(200) not null ,
    "RESOURCE_TYPE" VARCHAR(50) not null ,
    "MARK" VARCHAR(500),
    "CREATED_TIME" TIMESTAMP(6) not null ,
    "UPDATED_TIME" TIMESTAMP(6),
    "CREATED_BY" VARCHAR(50) not null ,
    "UPDATED_BY" VARCHAR(50),
    "IS_DELETE" INTEGER DEFAULT 0 NOT NULL,
    primary key("ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

comment on table "SXD_PLUGIN_RESOURCE" is '插件资源表';

comment on column "SXD_PLUGIN_RESOURCE"."FILE_ID" is '文件id';

comment on column "SXD_PLUGIN_RESOURCE"."USER_ID" is '用户id';

comment on column "SXD_PLUGIN_RESOURCE"."RESOURCE_NAME" is '资源名称';

comment on column "SXD_PLUGIN_RESOURCE"."RESOURCE_TYPE" is '资源类型';

comment on column "SXD_PLUGIN_RESOURCE"."MARK" is '备注';