alter table "EE_INDICATOR_SYSTEM" add column "IS_COPY" INT DEFAULT 0;
comment on column "EE_INDICATOR_SYSTEM"."IS_COPY" is '是否是复制 0-否，1-是';