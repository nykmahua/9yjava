update MODEL_CATEGORY_FORM set IS_DELETED = 0 where IS_DELETED is null;

drop table "MODEL_DELETED_FILE";

