
create table "SXD_SCENARIO_LIBRARY_LINK"
(
    "LIBRARY_LINK_ID" BIGINT identity(1, 1) not null ,
    "SCENARIO_ID" BIGINT not null ,
    "LIBRARY_ID" BIGINT not null ,
    "LIBRARY_VERSION_ID" BIGINT ,
    "LIBRARY_PATH" VARCHAR(50) not null ,
    primary key("LIBRARY_LINK_ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

alter table "SXD_SCENARIO_LIBRARY_LINK" add  unique("SCENARIO_ID","LIBRARY_ID");

comment on table "SXD_SCENARIO_LIBRARY_LINK" is '想定关联模型库';

comment on column "SXD_SCENARIO_LIBRARY_LINK"."LIBRARY_VERSION_ID" is '当版本id为空时，跟随最新版本';

comment on column "SXD_SCENARIO_LIBRARY_LINK"."LIBRARY_PATH" is '模型库在想定内的路径';


--迁移之前的数据
insert into SXD_SCENARIO_LIBRARY_LINK(scenario_id,library_id,library_path) select ID,LIBRARY_ID,'_library_' from SXD_SCENARIO where LIBRARY_ID is not null;

--移除想定表多余字段
alter table "SXD_SCENARIO" drop column "LIBRARY_ID";
