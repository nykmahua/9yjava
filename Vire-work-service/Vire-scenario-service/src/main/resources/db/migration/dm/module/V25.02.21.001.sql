-- 模型分类表增加可见性字段，1可见，0不可见
update "MODEL_CATEGORY_FORM" set TYPE = 'WSF_FUSION_CENTER' where TYPE = 'WSF_FUSION_PROCESSOR';

