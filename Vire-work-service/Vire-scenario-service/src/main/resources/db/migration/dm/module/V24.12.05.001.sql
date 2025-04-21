-- 删除行为组件
delete from MODEL_CATEGORY_FORM where SHOW_PATH = '实体模型.平台组件模型.行为组件';

-- 燃油组件 -> 供能装置
update MODEL_CATEGORY_FORM set CATEGORY_NAME = '供能装置' where SHOW_PATH = '实体模型.平台组件模型.其他组件.燃油组件';
update MODEL_CATEGORY_FORM set SHOW_PATH = replace(SHOW_PATH, '实体模型.平台组件模型.其他组件.燃油组件', '实体模型.平台组件模型.其他组件.供能装置') where SHOW_PATH like '实体模型.平台组件模型.其他组件.燃油组件%';

-- 运动组件 -> 推进器
update MODEL_CATEGORY_FORM set CATEGORY_NAME = '推进器' where SHOW_PATH = '实体模型.平台组件模型.运动组件';
update MODEL_CATEGORY_FORM set SHOW_PATH = replace(SHOW_PATH, '实体模型.平台组件模型.运动组件', '实体模型.平台组件模型.推进器') where SHOW_PATH like '实体模型.平台组件模型.运动组件%';

-- 武器组件 -> 能量投送器
update MODEL_CATEGORY_FORM set CATEGORY_NAME = '能量投送器' where SHOW_PATH = '实体模型.平台组件模型.武器组件';
update MODEL_CATEGORY_FORM set SHOW_PATH = replace(SHOW_PATH, '实体模型.平台组件模型.武器组件', '实体模型.平台组件模型.能量投送器') where SHOW_PATH like '实体模型.平台组件模型.武器组件%';

-- 新增量子任务处理器
INSERT INTO MODEL_CATEGORY_FORM (CATEGORY_NAME, PARENT_ID, CURRENT_CATEGORY, CREATED_TIME, UPDATED_TIME, CREATED_BY, UPDATED_BY, DESCRIP, CURRENT_LEVEL, ICON, UUID, TYPE, JSON, LIBRARY_ID, PARAMETER_FILE_PATH, AG_FILE_PATH, DLL_FILE_PATHS, ENGINE_PATH, ENGINE_CATEGORY_NAME, SHOW_PATH)
VALUES ('量子任务处理器', 1871, 3, '2024-12-03 16:37:59.756000', '2024-12-03 16:37:59.756000', '0', '0', '', 3, null, null, 'WSF_QUANTUM_TASKER_PROCESSOR', null, null, null, null, null, '实体模型.平台组件模型.处理器组件.量子任务处理器', '量子任务处理器', '实体模型.平台组件模型.处理器组件.量子任务处理器');

-- 新增行为组件
INSERT INTO MODEL_CATEGORY_FORM (CATEGORY_NAME, PARENT_ID, CURRENT_CATEGORY, CREATED_TIME, UPDATED_TIME, CREATED_BY, UPDATED_BY, DESCRIP, CURRENT_LEVEL, ICON, UUID, TYPE, JSON, LIBRARY_ID, PARAMETER_FILE_PATH, AG_FILE_PATH, DLL_FILE_PATHS, ENGINE_PATH, ENGINE_CATEGORY_NAME, SHOW_PATH)
VALUES ('行为组件', 1871, 3, '2024-12-03 16:37:59.756000', '2024-12-03 16:37:59.756000', '0', '0', '', 3, null, null, 'WSF_SCRIPT_PROCESSOR', null, null, null, null, null, '实体模型.平台组件模型.处理器组件.行为组件', '行为组件', '实体模型.平台组件模型.处理器组件.行为组件');
