alter table "TASK" add column("SHOW_NAME" VARCHAR(100));
update "TASK" set SHOW_NAME = substring(substring_index("NAME", ']', 1), 2);