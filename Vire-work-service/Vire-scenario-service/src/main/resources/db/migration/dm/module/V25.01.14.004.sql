-- 毁伤模型的的基类不能直接挂载至平台类型上
update MODEL_CATEGORY_FORM set TYPE = null where ENGINE_PATH like '实体模型.平台组件模型.其他组件.毁伤模型%';