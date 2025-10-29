alter table "MM_MODEL" add column("AUTHOR" VARCHAR(50));

alter table "MM_MODEL" add column("CREATE_TIME" TIMESTAMP(6));

comment on column "MM_MODEL"."AUTHOR" is '作者';

comment on column "MM_MODEL"."CREATE_TIME" is '创建时间';