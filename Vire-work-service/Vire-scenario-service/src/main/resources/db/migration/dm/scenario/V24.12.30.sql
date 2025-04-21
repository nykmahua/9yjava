create table "REPLAY_RECORD_GROUP"
(
    "ID" BIGINT identity(1, 1) not null ,
    "NAME" VARCHAR(50) not null ,
    "IS_DELETED" INTEGER not null default 0,
    "CREATED_BY" BIGINT not null ,
    "CREATED_TIME" TIMESTAMP(6) not null ,
    "UPDATED_BY" BIGINT not null ,
    "UPDATED_TIME" TIMESTAMP(6) not null ,
    primary key("ID")
) storage(initial 1, next 1, minextents 1, fillfactor 0);
comment on table "REPLAY_RECORD_GROUP" is '回放记录分组';
comment on column "REPLAY_RECORD_GROUP"."NAME" is '名称';

alter table "SXD_REPLAY_FILE" add column("GROUP_ID" BIGINT);
comment on column "SXD_REPLAY_FILE"."GROUP_ID" is '回放记录分组';