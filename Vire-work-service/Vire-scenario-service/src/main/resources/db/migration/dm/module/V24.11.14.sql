alter table "MODEL_CATEGORY_FORM" add column("LIBRARY_ID" INT null );
comment on column "MODEL_CATEGORY_FORM"."LIBRARY_ID" is '模型库ID';
alter table "MODEL_CATEGORY_FORM" add column("PARAMETER_FILE_PATH" VARCHAR(500));
alter table "MODEL_CATEGORY_FORM" add column("AG_FILE_PATH" VARCHAR(500));

alter table "EP_PARA_MODULE" add column("IS_INTEGRATION" INT default (0) not null );
comment on column "EP_PARA_MODULE"."IS_INTEGRATION" is '是否集成模型';

alter table "MODEL_CATEGORY_FORM" add column("DLL_FILE_PATHS" TEXT);