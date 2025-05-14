create table "EE_EVALUATION_FILE_DATA"
(
    "ID" BIGINT identity(1, 1) not null ,
    "DATA_SET_ID" BIGINT ,
    "FILE_NAME" VARCHAR(500),
    "FILE_TYPE" VARCHAR(50),
    "ITEM_FOR" VARCHAR(500),
    "ITEM_NAME" VARCHAR(500),
    "FILE_CONTENT" TEXT,
    primary key("ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

comment on table "EE_EVALUATION_FILE_DATA" is '效能评估文件数据';
comment on column "EE_EVALUATION_FILE_DATA"."DATA_SET_ID" is '数据集ID';
comment on column "EE_EVALUATION_FILE_DATA"."FILE_NAME" is '文件名称';
comment on column "EE_EVALUATION_FILE_DATA"."FILE_TYPE" is '文件类型,CSV';
comment on column "EE_EVALUATION_FILE_DATA"."ITEM_FOR" is '指标对象';
comment on column "EE_EVALUATION_FILE_DATA"."ITEM_NAME" is '指标项名称';
comment on column "EE_EVALUATION_FILE_DATA"."FILE_CONTENT" is '文件内容';
