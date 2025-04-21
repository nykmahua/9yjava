-- 添加是否集成模型的分类的标记
alter table "MODEL_LIBRARY" add column("IS_REMOTE" INTEGER NOT NULL DEFAULT 0);
alter table "MODEL_LIBRARY" add column("REMOTE_URI" VARCHAR(500));
alter table "MODEL_LIBRARY" add column("ACCESS_TOKEN" VARCHAR(500));
alter table "MODEL_LIBRARY" add column("BRANCH" VARCHAR(500));
alter table "MODEL_LIBRARY" add column("SUB_DIR" VARCHAR(500));

