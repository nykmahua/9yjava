alter table "EE_DATA_SET_INFO" add column "TASK_NAME" VARCHAR(100);
comment on column "EE_DATA_SET_INFO"."TASK_NAME" is '任务id';

alter table "EE_INDICATOR_SYSTEM_DATA_SET_CONFIG" add column "IS_COPY" INT DEFAULT 0;
comment on column "EE_INDICATOR_SYSTEM_DATA_SET_CONFIG"."IS_COPY" is '是否是复制 0-否，1-是';


