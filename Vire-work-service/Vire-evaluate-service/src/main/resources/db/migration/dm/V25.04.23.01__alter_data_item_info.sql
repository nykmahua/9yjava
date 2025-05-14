
-- 添加字段
alter table "EE_DATA_ITEM_INFO" add column "ITEM_TYPE" VARCHAR(50);
comment on column "EE_DATA_ITEM_INFO"."ITEM_TYPE" is '数据项类型';

update "EE_DATA_ITEM_INFO" set "ITEM_TYPE" = 'DYNAMIC';

alter table "EE_DATA_ITEM_INFO" alter column "ITEM_TYPE" set not null ;
