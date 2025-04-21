alter table "SXD_EXPERIMENT_DESIGN" alter column "IS_DELETE" set default (0);
alter table "SXD_EXPERIMENT_FACTOR" alter column "IS_DELETE" set default (0);
alter table "SXD_EXPERIMENT_FACTOR_DESIGN" alter column "IS_DELETE" set default (0);
alter table "SXD_EXPERIMENT_SIMPLE_SET" alter column "IS_DELETE" set default (0);


alter table "SXD_EXPERIMENT_DESIGN" alter column "IS_DELETE" set not null;
alter table "SXD_EXPERIMENT_FACTOR" alter column "IS_DELETE" set not null;
alter table "SXD_EXPERIMENT_FACTOR_DESIGN" alter column "IS_DELETE" set not null;
alter table "SXD_EXPERIMENT_SIMPLE_SET" alter column "IS_DELETE" set not null;

