create table "SXD_METRICS_INFO"
(
    "ID" BIGINT identity(1, 1) not null ,
    "METRICS_NAME" VARCHAR(500) not null,
    "METRICS_TYPE" VARCHAR(50),
    "TXT_FILE_NAME" VARCHAR(500),
    "TXT_CONTENT" TEXT,
    "CREATED_TIME" TIMESTAMP(6) not null ,
    "UPDATED_TIME" TIMESTAMP(6),
    "CREATED_BY" VARCHAR(50) not null ,
    "UPDATED_BY" VARCHAR(50),
    "IS_DELETE" INTEGER DEFAULT 0 NOT NULL,
    primary key("ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

comment on table "SXD_METRICS_INFO" is '想定可采集指标项';
comment on column "SXD_METRICS_INFO"."METRICS_NAME" is '指标名称';
comment on column "SXD_METRICS_INFO"."METRICS_TYPE" is '指标类型';
comment on column "SXD_METRICS_INFO"."TXT_FILE_NAME" is '脚本文件名';
comment on column "SXD_METRICS_INFO"."TXT_CONTENT" is '指标的脚本内容';



create table "SXD_SIMULATION_METRICS"
(
    "ID" BIGINT identity(1, 1) not null ,
    "SCENARIO_ID" BIGINT,
    "STARTUP_TXT" VARCHAR(500),
    "DESIGN_ID" BIGINT,
    "TYPE" VARCHAR(50) not null ,
    "METRICS_ID" BIGINT not null ,
    "CREATED_TIME" TIMESTAMP(6) not null ,
    "UPDATED_TIME" TIMESTAMP(6),
    "CREATED_BY" VARCHAR(50) not null ,
    "UPDATED_BY" VARCHAR(50),
    "IS_DELETE" INTEGER DEFAULT 0 NOT NULL,
    primary key("ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

comment on table "SXD_SIMULATION_METRICS" is '仿真采集配置';
comment on column "SXD_SIMULATION_METRICS"."SCENARIO_ID" is '想定id';
comment on column "SXD_SIMULATION_METRICS"."STARTUP_TXT" is '使用的启动文件';
comment on column "SXD_SIMULATION_METRICS"."DESIGN_ID" is '实验id，配置关联至实验ID';
comment on column "SXD_SIMULATION_METRICS"."TYPE" is '配置的类型,关联想定、关联实验';
comment on column "SXD_SIMULATION_METRICS"."METRICS_ID" is '指标ID';