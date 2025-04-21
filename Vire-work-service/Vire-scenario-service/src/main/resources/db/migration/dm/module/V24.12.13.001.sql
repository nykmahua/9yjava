alter table "MODEL_RESOURCE_LIBRARY" add column("RANDOM_ID" VARCHAR(50));
alter table "MODEL_RESOURCE_LIBRARY" add column("EXPIRE_TIME" BIGINT);
comment on column "MODEL_RESOURCE_LIBRARY"."RANDOM_ID" is '缓存ID';