--删除想定表，rst_json字段
alter table "SXD_SCENARIO" drop column "RST_JSON";
--删除想定表，content字段
alter table "SXD_SCENARIO" drop column "CONTENT";
--想定表描述最大8000
alter table "SXD_SCENARIO" modify "DESCRIBED" VARCHAR(8000);