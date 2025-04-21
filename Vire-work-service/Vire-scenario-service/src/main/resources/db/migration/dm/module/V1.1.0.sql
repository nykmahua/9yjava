-- 20241014-20241020

-- 资源库表增加IS_DELETE字段
alter table "MODEL_RESOURCE_LIBRARY" add column("IS_DELETE" INTEGER default (0) not null );
comment on column "MODEL_RESOURCE_LIBRARY"."IS_DELETE" is '是否删除, 1删除，0未删除';

-- 模型库增加IS_DELETE字段
alter table "MODEL_LIBRARY" add column("IS_DELETE" INTEGER default (0) not null );
comment on column "MODEL_LIBRARY"."IS_DELETE" is '是否删除, 1删除，0未删除';

-- 模型元配置, 存储resourceId变更为存储resourceName
alter table "MODEL_META_INFO" alter column "THREE_RESOURCE_ID" rename to THREE_RESOURCE;
alter table "MODEL_META_INFO" modify "THREE_RESOURCE" VARCHAR(50);
comment on column "MODEL_META_INFO"."THREE_RESOURCE" is '三维模型';

alter table "MODEL_META_INFO" alter column "IMAGE_RESOURCE_ID" rename to IMAGE_RESOURCE;
alter table "MODEL_META_INFO" modify "IMAGE_RESOURCE" VARCHAR(50);

-- 模型元配置, 增加MODEL_CLASSIFICATION用于存放第一级分类
alter table "MODEL_META_INFO" add column("MODEL_CLASSIFICATION" VARCHAR(255));
comment on column "MODEL_META_INFO"."MODEL_CLASSIFICATION" is '导入的分类第一级';
comment on column "MODEL_META_INFO"."CLASSIFICATION" is '完整分类，用作模型的分类';
comment on column "MODEL_META_INFO"."MODEL_TYPE_FIR" is '分类第二级';
comment on column "MODEL_META_INFO"."MODEL_TYPE_SEC" is '分类第三级';