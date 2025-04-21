-- 插件资源表新增字段AUTO_LOAD

alter table "SXD_PLUGIN_RESOURCE" add column("AUTO_LOAD" TINYINT default (0));

comment on column "SXD_PLUGIN_RESOURCE"."AUTO_LOAD" is '是否自动加载';