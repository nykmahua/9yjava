alter table SXD_SCENARIO add column("TAGS" VARCHAR(8000) default ('["txt"]') not null );

comment on column SXD_SCENARIO."TAGS" is '标签';