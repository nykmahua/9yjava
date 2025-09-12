-- 新加实验场景
alter table "SXD_EXPERIMENT_DESIGN" add column "DESIGN_SCENARIO" TEXT;
comment on column "SXD_EXPERIMENT_DESIGN"."DESIGN_SCENARIO" is '实验场景';

-- 去除想定id必空
alter table "SXD_EXPERIMENT_DESIGN" modify "SCENARIO_ID" BIGINT NULL;