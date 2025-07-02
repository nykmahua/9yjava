create table "REVIEWER_FILE"
(
    "ID" BIGINT identity(1, 1) not null ,
    "NAME" VARCHAR(500) not null,
    "FILE_ID" BIGINT,
    "FILE_TYPE" VARCHAR(20),
    "DATA" VARCHAR(1000) ,
    "CREATED_TIME" TIMESTAMP(6) not null ,
    primary key("ID")
)
storage(initial 1, next 1, minextents 1, fillfactor 0);

comment on table "REVIEWER_FILE" is '想定可采集指标项';
comment on column "REVIEWER_FILE"."NAME" is '指标名称';
