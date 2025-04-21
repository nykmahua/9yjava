alter table "SXD_REPLAY_FILE" add column("USER_ID" BIGINT);
alter table "SXD_REPLAY_FILE" add column("IS_COMMON" INTEGER default (0) not null );
comment on column "SXD_REPLAY_FILE"."USER_ID" is '跑出回放记录的用户ID';
comment on column "SXD_REPLAY_FILE"."IS_COMMON" is '0 非公共，1公共';