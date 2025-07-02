alter table "LC_FORCE_PROGRAMMING" add column "USER_ID" BIGINT;
comment on column "LC_FORCE_PROGRAMMING"."USER_ID" is '用户id';

alter table "LC_FORCE_PROGRAMMING" add column "CREATE_TIME" DATETIME(6) DEFAULT CURRENT_TIMESTAMP();
comment on column "LC_FORCE_PROGRAMMING"."CREATE_TIME" is '创建时间';

alter table "LC_FORCE_PROGRAMMING" add column "UPDATE_TIME" DATETIME(6) DEFAULT CURRENT_TIMESTAMP();
comment on column "LC_FORCE_PROGRAMMING"."UPDATE_TIME" is '修改时间';

alter table "LC_FORCE_PROGRAMMING" add column "ADDRESS" VARCHAR(200);
comment on column "LC_FORCE_PROGRAMMING"."ADDRESS" is '地址';



