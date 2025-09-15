-- 新加实验场景
alter table "SXD_EXPERIMENT_DESIGN" add column "DESIGN_SCENARIO" TEXT;
comment on column "SXD_EXPERIMENT_DESIGN"."DESIGN_SCENARIO" is '实验场景';

alter table "SXD_EXPERIMENT_DESIGN" add column "USER_ID" BIGINT;
comment on column "SXD_EXPERIMENT_DESIGN"."USER_ID" is '用户id';

-- 去除想定id必空
alter table "SXD_EXPERIMENT_DESIGN" modify "SCENARIO_ID" BIGINT NULL;