-- 将cluster转换为 non-cluster
create cluster  index "tmp" on "SXD_FORCE_SCENARIO_LIST"("FORCE_ID") storage(initial 1,next 1,minextents 1);
drop index "tmp";
-- 将FILE_LIST VARCHAR -> TEXT
alter table "SXD_FORCE_SCENARIO_LIST" add column("FORCE_GEN_ID_TMP" TEXT);
update SXD_FORCE_SCENARIO_LIST set FORCE_GEN_ID_TMP = FORCE_GEN_ID;
alter table "SXD_FORCE_SCENARIO_LIST" drop column "FORCE_GEN_ID";
alter table "SXD_FORCE_SCENARIO_LIST" alter column "FORCE_GEN_ID_TMP" rename to "FORCE_GEN_ID";