-- 添加是否集成模型的分类的标记
alter table "SXD_SCENARIO" add column("IS_REMOTE" INTEGER NOT NULL DEFAULT 0);
alter table "SXD_SCENARIO" add column("REMOTE_URI" VARCHAR(500));
alter table "SXD_SCENARIO" add column("ACCESS_TOKEN" VARCHAR(500));
alter table "SXD_SCENARIO" add column("BRANCH" VARCHAR(500));
alter table "SXD_SCENARIO" add column("SUB_DIR" VARCHAR(500));

alter table "SXD_SCENARIO" add column("STATUS" VARCHAR(20));
alter table "SXD_SCENARIO" add column("LAST_SYNC_COMMIT" VARCHAR(64));
