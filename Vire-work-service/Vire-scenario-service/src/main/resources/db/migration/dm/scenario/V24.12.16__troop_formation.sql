
create table "SXD_TROOP_FORMATION_RELATION"
(
    "RELATION_ID" BIGINT identity(1, 1) not null ,
    "PARENT_RELATION_ID" BIGINT ,
    "LINK_RELATION_ID" BIGINT ,
    "QUANTITY" INTEGER not null ,
    "ORDER_NUM" BIGINT not null ,
    "RELATION_TYPE" varchar(50) not null ,
    "LIBRARY_ID" BIGINT not null ,
    "TYPE" VARCHAR(50) not null ,
    "NAME" VARCHAR(250) not null ,
    "PLAT_TYPE_NAME" VARCHAR(200) ,
    "LAYOUT_METHOD" VARCHAR(50) not null ,
    "GRID_SIZE" VARCHAR(50) not null ,
    primary key("RELATION_ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

alter table "SXD_TROOP_FORMATION_RELATION" add  unique("PARENT_RELATION_ID", "ORDER_NUM");

comment on table "SXD_TROOP_FORMATION_RELATION" is '兵力编组树结构关联表';


comment on column "SXD_TROOP_FORMATION_RELATION"."QUANTITY" is '数量';
comment on column "SXD_TROOP_FORMATION_RELATION"."ORDER_NUM" is '分组内排序';
comment on column "SXD_TROOP_FORMATION_RELATION"."RELATION_TYPE" is '关联类型,REAL、LINK';
comment on column "SXD_TROOP_FORMATION_RELATION"."LIBRARY_ID" is '模型库ID';
comment on column "SXD_TROOP_FORMATION_RELATION"."TYPE" is '编组类型';
comment on column "SXD_TROOP_FORMATION_RELATION"."NAME" is '名称';
comment on column "SXD_TROOP_FORMATION_RELATION"."PLAT_TYPE_NAME" is '平台类型名称';
comment on column "SXD_TROOP_FORMATION_RELATION"."LAYOUT_METHOD" is '布局方式';
comment on column "SXD_TROOP_FORMATION_RELATION"."GRID_SIZE" is '网格间距';


create table "SXD_TROOP_FORMATION_LAYOUT"
(
    "LAYOUT_ID" BIGINT identity(1, 1) not null ,
    "RELATION_ID" BIGINT not null ,
    "PARENT_RELATION_ID" BIGINT ,
    "LAYOUT_NAME" VARCHAR(250) not null ,
    "ORDER_NUM" INTEGER not null ,
    "IS_ORIGIN" INTEGER not null ,
    "X" INTEGER not null ,
    "Y" INTEGER not null ,
    "Z" INTEGER not null ,
    primary key("LAYOUT_ID")
)
    storage(initial 1, next 1, minextents 1, fillfactor 0)
;

alter table "SXD_TROOP_FORMATION_LAYOUT" add unique("PARENT_RELATION_ID", "ORDER_NUM");

comment on table "SXD_TROOP_FORMATION_LAYOUT" is '兵力编组布局表';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."PARENT_RELATION_ID" is '父级节点id';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."LAYOUT_NAME" is '布局名称';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."IS_ORIGIN" is '是否为原点';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."X" is '网格位置-水平方向，向右';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."Y" is '网格位置-垂直方向，向下';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."Z" is '网格位置-高度，上';
comment on column "SXD_TROOP_FORMATION_LAYOUT"."ORDER_NUM" is '布局排序';
