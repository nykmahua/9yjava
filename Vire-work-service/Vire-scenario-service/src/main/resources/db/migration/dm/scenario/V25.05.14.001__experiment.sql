alter table "SXD_EXPERIMENT_FACTOR" drop column "PLATTYPE_NAME";

alter table "SXD_EXPERIMENT_FACTOR" add column("COMPONENT_NAME" VARCHAR(200));
comment on column "SXD_EXPERIMENT_FACTOR"."COMPONENT_NAME" is '所属组件接口';


alter table "SXD_EXPERIMENT_FACTOR" add column("NAME_ZH" VARCHAR(500));
comment on column "SXD_EXPERIMENT_FACTOR"."NAME_ZH" is '因子中文名';

--添加字段
alter table "SXD_EXPERIMENT_SIMPLE_SET" add column("DATA_SET_NAME" VARCHAR(500));
comment on column "SXD_EXPERIMENT_SIMPLE_SET"."DATA_SET_NAME" is '样本集名称';


--添加字段
alter table "SXD_EXPERIMENT_SIMPLE_SET" add column("DATA_SIZE" BIGINT);
comment on column"SXD_EXPERIMENT_SIMPLE_SET"."DATA_SIZE" is '样本数量';

-- 更新旧数据
update SXD_EXPERIMENT_SIMPLE_SET set DATA_SIZE = (select count(*) from jsonb_array_elements(DATA)) where DATA_SIZE is null;
--设置为非空
alter table "SXD_EXPERIMENT_SIMPLE_SET" alter column "DATA_SIZE" set not null;


--修改名称长度为500
alter table "SXD_EXPERIMENT_FACTOR" modify "NAME" VARCHAR(500);