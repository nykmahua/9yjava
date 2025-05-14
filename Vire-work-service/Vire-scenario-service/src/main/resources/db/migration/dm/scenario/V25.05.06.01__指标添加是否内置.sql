alter table "SXD_METRICS_INFO" add column "SYSTEM_BUILD_IN" INT not null default 1;
comment on column "SXD_METRICS_INFO"."SYSTEM_BUILD_IN" is '是否系统内置';
