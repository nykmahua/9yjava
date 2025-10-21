alter table "M_ATOMIC_ACTION_SCHEME" add column("SCHEME_TYPE" INTEGER);

comment on column "M_ATOMIC_ACTION_SCHEME"."SCHEME_TYPE" is '方案类型';