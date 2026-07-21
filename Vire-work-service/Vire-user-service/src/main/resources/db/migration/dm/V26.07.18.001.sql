alter table "U_USER" add column("IS_STUDENT" INTEGER default (1) not null );
comment on column "U_USER"."IS_STUDENT" is '是否为学院, 1学员，0不是学员';


UPDATE "U_USER" SET "IS_STUDENT" = 0 WHERE user_name = 'admin';
