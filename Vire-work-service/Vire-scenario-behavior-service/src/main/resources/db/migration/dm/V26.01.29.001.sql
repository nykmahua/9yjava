alter table "M_ATOMIC_ACTION" add column("NODE_TYPE" INTEGER);

comment on column "M_ATOMIC_ACTION"."NODE_TYPE" is '节点类型';