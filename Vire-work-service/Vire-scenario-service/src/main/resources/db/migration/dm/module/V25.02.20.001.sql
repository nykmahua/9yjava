-- 模型分类表增加可见性字段，1可见，0不可见
alter table "MODEL_CATEGORY_FORM" add column("VISIBILITY" INTEGER default (1) not null);

