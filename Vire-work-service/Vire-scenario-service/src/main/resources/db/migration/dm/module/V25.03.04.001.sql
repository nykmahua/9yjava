-- 添加是否集成模型的分类的标记
alter table "MODEL_CATEGORY_FORM" add column("IS_INTEGRATION" INTEGER NOT NULL DEFAULT 0);
