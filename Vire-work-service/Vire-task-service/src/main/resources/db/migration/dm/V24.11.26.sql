alter table "TASK" add column("REASON" INTEGER);
comment on column "TASK"."REASON" is '原因';

alter table "TASK" alter column "TASK_M_ID" set null;