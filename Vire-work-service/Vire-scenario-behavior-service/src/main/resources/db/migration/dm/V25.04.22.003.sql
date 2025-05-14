-- 添加行为分类的 行为类型、标签、描述
alter table BEHAVIOR_CATEGORY add "DESC" VARCHAR(5000);
alter table BEHAVIOR_CATEGORY add "LABEL" VARCHAR(100);
alter table BEHAVIOR_CATEGORY add "BEHAVIOR_TYPE" VARCHAR(10);

