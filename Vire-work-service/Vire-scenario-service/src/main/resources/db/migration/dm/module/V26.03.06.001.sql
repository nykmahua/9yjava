alter table"MODEL_RESOURCE_LIBRARY" add column("COVER_URL" VARCHAR(200));

comment on column "MODEL_RESOURCE_LIBRARY"."COVER_URL" is '封面';
