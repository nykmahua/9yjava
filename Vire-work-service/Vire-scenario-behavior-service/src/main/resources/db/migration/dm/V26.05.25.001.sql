alter table "BEHAVIOR_PARAM" add column("REMARK" VARCHAR(200));
comment on column "BEHAVIOR_PARAM"."REMARK" is '备注';

alter table "BEHAVIOR_PARAM" add column("SORT" INTEGER);
comment on column "BEHAVIOR_PARAM"."SORT" is '排序';
