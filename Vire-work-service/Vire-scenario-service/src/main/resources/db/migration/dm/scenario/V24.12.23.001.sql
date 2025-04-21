-- 将cluster转换为 non-cluster
create cluster  index "tmp" on "SXD_REPLAY_FILE"("SOURCE_ID") storage(initial 1,next 1,minextents 1);
drop index "tmp";
-- 将FILE_LIST VARCHAR -> TEXT
alter table "SXD_REPLAY_FILE" add column("FILE_LIST_TMP" TEXT);
update SXD_REPLAY_FILE set FILE_LIST_TMP = FILE_LIST;
alter table "SXD_REPLAY_FILE" drop column "FILE_LIST";
alter table "SXD_REPLAY_FILE" alter column "FILE_LIST_TMP" rename to "FILE_LIST";