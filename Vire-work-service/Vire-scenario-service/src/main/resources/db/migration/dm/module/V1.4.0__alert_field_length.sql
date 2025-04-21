
alter table "MODEL_META_INFO" modify "MODULE" VARCHAR(500);

alter table "MODEL_META_INFO" modify "SYMBOL" VARCHAR(500);

alter table "MODEL_META_INFO" modify "THREE_RESOURCE" VARCHAR(500);

alter table "MODEL_META_INFO" modify "IMAGE_RESOURCE" VARCHAR(500);


-- 资源库名称长度
alter table "MODEL_RESOURCE_LIBRARY" modify "NAME" VARCHAR(500);

