create table "EWX_CLOUD_SCENARIO_LHR"."SXD_SCENARIO_EDIT_CACHE"
(
	"SCENARIO_ID" BIGINT not null  unique ,
	"SCENARIO_EDIT_ID" CHAR(32),
	"START_FILE_NAME" VARCHAR(255),
	"SERVER_UNIQUE" VARCHAR(50),
	"CREATED_TIME" TIMESTAMP(6) not null ,
	"UPDATED_TIME" TIMESTAMP(6) not null ,
	primary key("SCENARIO_ID")
)
storage(initial 1, next 1, minextents 1, fillfactor 0);

comment on table "EWX_CLOUD_SCENARIO_LHR"."SXD_SCENARIO_EDIT_CACHE" is '想定编辑记录表';
comment on column "EWX_CLOUD_SCENARIO_LHR"."SXD_SCENARIO_EDIT_CACHE"."SCENARIO_EDIT_ID" is '想定编辑ID';
comment on column "EWX_CLOUD_SCENARIO_LHR"."SXD_SCENARIO_EDIT_CACHE"."START_FILE_NAME" is '启动文件';
comment on column "EWX_CLOUD_SCENARIO_LHR"."SXD_SCENARIO_EDIT_CACHE"."SERVER_UNIQUE" is '想定服务唯一标识';