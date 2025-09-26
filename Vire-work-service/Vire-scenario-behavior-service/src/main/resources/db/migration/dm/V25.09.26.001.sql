alter table "M_ATOMIC_ACTION_SCHEME" add column "ZIP_URL" VARCHAR(255);
comment on column "M_ATOMIC_ACTION_SCHEME"."ZIP_URL" is '行为zip文件地址';

alter table "M_ATOMIC_ACTION_SCHEME" add column "FILE_ID" BIGINT;
comment on column "M_ATOMIC_ACTION_SCHEME"."FILE_ID" is 'minio文件ID';