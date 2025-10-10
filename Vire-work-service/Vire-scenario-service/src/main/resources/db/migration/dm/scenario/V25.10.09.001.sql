alter table "SXD_SCENARIO" add column "SCENARIO_FORMAT" VARCHAR(50);
comment on column "SXD_SCENARIO"."SCENARIO_FORMAT" is '想定文件格式';