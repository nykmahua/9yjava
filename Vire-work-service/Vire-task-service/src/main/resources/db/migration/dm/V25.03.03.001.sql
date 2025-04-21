-- 试验设计ID
alter table "TASK_M" add column("DESIGN_ID" BIGINT);
-- 任务的执行批次ID
alter table "TASK_M" add column("BATCH_ID" VARCHAR(50));
