alter table "SXD_TROOP_FORMATION_RELATION" add column("GRID_X_LIMIT" INT);

alter table "SXD_TROOP_FORMATION_RELATION" add column("GRID_Y_LIMIT" INT);

comment on column "SXD_TROOP_FORMATION_RELATION"."GRID_X_LIMIT" is '横向网格大小限制';

comment on column "SXD_TROOP_FORMATION_RELATION"."GRID_Y_LIMIT" is '垂直网格大小限制';