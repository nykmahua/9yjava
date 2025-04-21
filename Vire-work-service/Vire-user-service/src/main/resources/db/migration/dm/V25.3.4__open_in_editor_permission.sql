SET IDENTITY_INSERT U_PERMISSION ON;
INSERT INTO U_PERMISSION (ID, PARENT_ID, PARENT_PATH, TYPE, CODE, NAME, LEVEL, CREATE_TIME, UPDATE_TIME, REMARK) VALUES (59, 5, '5', 2, 'CASE_GROUP_OPEN_IN_EDITOR', '编辑器打开', 1, '2024-10-29 16:52:29.706000', '2024-10-29 16:52:29.706000', '可以使用编辑器打开该案例');
SET IDENTITY_INSERT U_PERMISSION OFF;

insert into U_ROLE_PERMISSION(role_id, permission_id)
select (select id from u_role where name = '超级管理员' limit 1), ID from U_PERMISSION
WHERE CODE in ('CASE_GROUP_OPEN_IN_EDITOR');

insert into U_ROLE_PERMISSION(role_id, permission_id)
select (select id from u_role where name = '系统管理员' limit 1), ID from U_PERMISSION
WHERE CODE in ('CASE_GROUP_OPEN_IN_EDITOR');

insert into U_ROLE_PERMISSION(role_id, permission_id)
select (select id from u_role where name = '场景开发人员' limit 1), ID from U_PERMISSION
WHERE CODE in ('CASE_GROUP_OPEN_IN_EDITOR');
