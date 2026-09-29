-- DM generates the old single-column unique constraint name automatically.
-- Keep this anonymous block on one line because JdbcSqlExecutor splits SQL by semicolons.
BEGIN FOR c IN (SELECT a.CONSTRAINT_NAME
                  FROM DBA_CONSTRAINTS a
                  JOIN ALL_CONS_COLUMNS b
                    ON a.OWNER = b.OWNER AND a.CONSTRAINT_NAME = b.CONSTRAINT_NAME
                 WHERE a.OWNER = SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA')
                   AND a.TABLE_NAME = 'SXD_ELEVATION_SCENARIO_RELATION'
                   AND a.CONSTRAINT_TYPE = 'U'
                   AND b.COLUMN_NAME = 'ELEVATION_FILE_ID'
                   AND NOT EXISTS (SELECT 1
                                     FROM ALL_CONS_COLUMNS c2
                                    WHERE c2.OWNER = a.OWNER
                                      AND c2.CONSTRAINT_NAME = a.CONSTRAINT_NAME
                                      AND c2.POSITION <> 1)) LOOP EXECUTE IMMEDIATE 'ALTER TABLE "SXD_ELEVATION_SCENARIO_RELATION" DROP CONSTRAINT "' || c.CONSTRAINT_NAME || '"'; END LOOP; END;

ALTER TABLE "SXD_ELEVATION_SCENARIO_RELATION"
    ADD CONSTRAINT "UK_ELEVATION_SCENARIO_FILE_SCENARIO"
        UNIQUE("ELEVATION_FILE_ID", "SCENARIO_ID");
