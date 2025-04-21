alter table "SXD_REPLAY_FILE" add column("UNIQUE_ID" VARCHAR(64));
alter table "SXD_REPLAY_FILE" add column("STATE" INTEGER default 1 not null);
