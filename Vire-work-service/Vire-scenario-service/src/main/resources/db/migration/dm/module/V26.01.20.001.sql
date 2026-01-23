alter table"MM_PLAT_COMPONENT_PARAM" add column("IS_EDIT" VARCHAR(10));

comment on column "MM_PLAT_COMPONENT_PARAM"."IS_EDIT" is '是否修改';