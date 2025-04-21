-- 目标特性的基类不能直接挂载至平台类型上
update MODEL_CATEGORY_FORM set TYPE = null where SHOW_PATH like '装备模型.平台部件模型.其他.目标特性模型%';
