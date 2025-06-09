-- 删除角色与MODEL_META_INFO权限的关联关系
delete from U_ROLE_PERMISSION where PERMISSION_ID in (select ID from U_PERMISSION where PARENT_ID = (select ID from U_PERMISSION where TYPE  = 1 and CODE = 'MODEL_META_DATA'));

-- 删除MODEL_META_INFO权限
delete from U_PERMISSION where PARENT_ID = (select ID from U_PERMISSION where TYPE  = 1 and CODE = 'MODEL_META_DATA');
delete from U_PERMISSION where TYPE  = 1 and CODE = 'MODEL_META_DATA';
