CREATE TABLE "PLUGIN_MARKET"
(
    "ID" BIGINT IDENTITY(1, 1) NOT NULL,
    "NAME" VARCHAR(50),
    "SIGN" VARCHAR(50),
    "ICON" VARCHAR(50),
    "ENABLE" VARCHAR(10),
    "DESCRIPTION" VARCHAR(2000),
    "RELEASE_TIME" TIMESTAMP(6),
    "CREATED_TIME" TIMESTAMP(6),
    "UPDATED_TIME" TIMESTAMP(6),
    "CREATED_BY" VARCHAR(50),
    "UPDATED_BY" VARCHAR(50),
    "IS_DELETE" VARCHAR(10),
    "PLUGIN_TYPE" VARCHAR(50),
    "IS_VISIBLE" VARCHAR(10),
    "SORT" INTEGER,
    NOT CLUSTER PRIMARY KEY("ID")) STORAGE(ON "MAIN", CLUSTERBTR) ;

COMMENT ON TABLE "PLUGIN_MARKET" IS '插件市场表';
COMMENT ON COLUMN "PLUGIN_MARKET"."CREATED_BY" IS '创建人';
COMMENT ON COLUMN "PLUGIN_MARKET"."CREATED_TIME" IS '创建时间';
COMMENT ON COLUMN "PLUGIN_MARKET"."DESCRIPTION" IS '描述';
COMMENT ON COLUMN "PLUGIN_MARKET"."ENABLE" IS '是否启用';
COMMENT ON COLUMN "PLUGIN_MARKET"."ICON" IS '图标';
COMMENT ON COLUMN "PLUGIN_MARKET"."IS_DELETE" IS '逻辑删除';
COMMENT ON COLUMN "PLUGIN_MARKET"."IS_VISIBLE" IS '是否显示';
COMMENT ON COLUMN "PLUGIN_MARKET"."NAME" IS '名称';
COMMENT ON COLUMN "PLUGIN_MARKET"."PLUGIN_TYPE" IS '插件类型';
COMMENT ON COLUMN "PLUGIN_MARKET"."RELEASE_TIME" IS '发布时间';
COMMENT ON COLUMN "PLUGIN_MARKET"."SIGN" IS '标识符';
COMMENT ON COLUMN "PLUGIN_MARKET"."SORT" IS '排序';
COMMENT ON COLUMN "PLUGIN_MARKET"."UPDATED_BY" IS '修改人';
COMMENT ON COLUMN "PLUGIN_MARKET"."UPDATED_TIME" IS '修改时间';

SET IDENTITY_INSERT PLUGIN_MARKET ON;
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (1, '电磁覆盖', 'electromagnetism-coverage', 'radar', '1', '电磁覆盖范围的功能', '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 7);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (2, '任务分配', 'task-allocation', 'plugin-task-status', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 9);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (3, '类型列表', 'platform-types', 'plugin-type-list', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 4);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (4, '平台列表', 'platform-deploy', 'plugin-platform-deploy', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 1);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (5, '指挥链', 'commands-chain', 'plugin-commands-chain', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 8);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (6, '路径规划', 'locus-list', 'plugin-locus-list', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 2);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (7, '区域规划', 'area-list', 'plugin-area-list', '1', '绘制区域功能', '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 3);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (8, '环境配置', 'environment-config', 'plugin-environment-config', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 5);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (9, '兵力编成', 'troopPondManager', 'aircraft', '1', 'dadda', '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'scenario', '1', 6);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (10, '路径规划', 'path-planning', 'plugin-path-planning', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 7);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (11, '用频状态', 'frequency-status', 'operator', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 6);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (12, '任务列表', 'task-allocation', 'plugin-task-status', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 4);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (13, '创建平台', 'runner-add-platform', 'plugin-platform-deploy', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 3);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (14, '平台组件', 'runner-platform-subassembly', 'assemble', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 1);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (15, '运动控制', 'sport-control', 'plugin-sport-control', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 5);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (16, '武器列表', 'weapon-list', 'sighting', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_run', '1', 2);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (17, '数据采集可视化', 'data-collect-visual', 'norm', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_playback', '1', 6);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (18, '任务列表', 'task-allocation', 'plugin-task-status', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_playback', '1', 3);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (19, '交战统计', 'statistics-list', 'plugin-fight-statistics', '1', '交战信息描述', '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_playback', '1', 2);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (20, '事件列表', 'event-list', 'plugin-event-list', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_playback', '1', 4);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (21, '行为分析', 'behavior-tree', 'subassembly-processor', '1', '平台各种行为的分析平台各种行为的分析平台各种行为的分析平台各种行为的分析平台各种行为的分析', '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_playback', '1', 1);
insert into "PLUGIN_MARKET" ("ID","NAME","SIGN","ICON","ENABLE","DESCRIPTION","RELEASE_TIME","CREATED_TIME","UPDATED_TIME","CREATED_BY","UPDATED_BY","IS_DELETE","PLUGIN_TYPE","IS_VISIBLE","SORT") values (22, '传感器', 'sensor-report', 'plugin-evaluation-result', '1', null, '2026-01-14 11:19:18.591000', null, null, null, null, '0', 'simulation_playback', '1', 5);
SET IDENTITY_INSERT PLUGIN_MARKET OFF;