
-- 用户管理
insert into U_PERMISSION(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values (0, null, 1, 'USER_MANAGEMENT', '用户管理权限', null, '', current_timestamp(), current_timestamp());

-- 个人中心
insert into U_PERMISSION(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values (0, null, 1, 'PERSONAL_MANAGEMENT', '个人管理权限', null, '', current_timestamp(), current_timestamp());

-- 用户管理-权限管理
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'USER_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'USER_MANAGEMENT'),
        1,
        'PERMISSION_MANAGEMENT', '权限管理权限',
        null,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-角色管理
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'USER_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'USER_MANAGEMENT'),
        1,
        'ROLE_MANAGEMENT', '角色管理权限',
        null,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'USER_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'USER_MANAGEMENT'),
        1,
        'ACCOUNT_MANAGEMENT', '账户管理权限',
        null,
        '',
        current_timestamp(), current_timestamp());

-- 个人中心-基本信息
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'PERSONAL_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'PERSONAL_MANAGEMENT'),
        1,
        'BASE_INFO', '基本信息权限',
        null,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-权限管理-权限树
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'PERMISSION_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'PERMISSION_MANAGEMENT'),
        2,
        'PERMISSION_TREE', '获取权限树权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-角色管理-添加角色
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ROLE_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ROLE_MANAGEMENT'),
        2,
        'ROLE_ADD', '添加角色权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-角色管理-角色列表
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ROLE_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ROLE_MANAGEMENT'),
        2,
        'ROLE_LIST', '获取角色列表权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-角色管理-更新角色
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ROLE_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ROLE_MANAGEMENT'),
        2,
        'ROLE_UPDATE', '更新角色权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-角色管理-删除角色
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ROLE_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ROLE_MANAGEMENT'),
        2,
        'ROLE_DELETE', '删除角色权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-角色管理-删除角色
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ROLE_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ROLE_MANAGEMENT'),
        2,
        'ROLE_PERMISSION_LIST', '获取角色权限树权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理-添加账户
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'ACCOUNT_ADD', '添加账户权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理-账户列表
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'ACCOUNT_LIST', '获取账户列表权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理-更新用户
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'ACCOUNT_UPDATE', '更新账户权限',
        1,
        '',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理-删除用户
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'ACCOUNT_DELETE', '删除账户权限',
        1,
        '删除账户',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理-冻结用户
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'ACCOUNT_FROZEN', '冻结账户权限',
        1,
        '冻结/解冻账户',
        current_timestamp(), current_timestamp());

-- 用户管理-账户管理-重置账户密码
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'ACCOUNT_RESET_PASSWORD', '重置账户密码权限',
        1,
        '重置账户密码',
        current_timestamp(), current_timestamp());

-- 个人中心-基本信息-更新个人密码
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'ACCOUNT_MANAGEMENT'),
        2,
        'OPER_LOG_LIST', '操作记录查看权限',
        3,
        '操作记录查看',
        current_timestamp(), current_timestamp());

-- 个人中心-基本信息-个人基本信息
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'BASE_INFO'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'BASE_INFO'),
        2,
        'PERSONAL_BASE_INFO', '个人基本信息查看权限',
        3,
        '个人基本信息查看',
        current_timestamp(), current_timestamp());

-- 个人中心-基本信息-个人权限信息
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'BASE_INFO'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'BASE_INFO'),
        2,
        'PERSONAL_PERMISSION_INFO', '个人权限信息查看权限',
        3,
        '个人权限信息查看',
        current_timestamp(), current_timestamp());

-- 个人中心-基本信息-更新个人密码
insert into u_permission(parent_id, parent_path, type, code, name, level, remark, create_time, update_time)
values ((select id from u_permission where code = 'BASE_INFO'),
        (select concat(if(parent_path is null, '', concat(parent_path, '-')), id) from u_permission where code = 'BASE_INFO'),
        2,
        'PERSONAL_PASSWORD_UPDATE', '个人密码更新权限',
        3,
        '更新个人密码',
        current_timestamp(), current_timestamp());

-- 创建角色
insert into U_ROLE(permission_level, remark, name)
values (1, '', '超级管理员'),
       (1, '', '游客');
-- 创建角色与权限的关联
insert into U_ROLE_PERMISSION(role_id, permission_id)
select (select id from u_role where name = '超级管理员' limit 1), ID from U_PERMISSION WHERE TYPE = 2;
insert into U_ROLE_PERMISSION(role_id, permission_id)
select (select id from u_role where name = '游客' limit 1), ID from U_PERMISSION WHERE TYPE = 2;

-- 创建用户 vire/vire
insert into U_USER(password, show_name, gender, birth_date, phone_number, email, remark, user_name)
values ('c0a3538c9664ed99ff1cb2df3b7dc94f', 'vire', 1, date_format(current_timestamp(), '%Y/%m/%d'), '', '', '', 'vire');
-- 创建用户与角色的关联
insert into U_USER_ROLE(user_id, role_id, role_name)
values ((select id from U_USER where USER_NAME = 'vire' limit 1), (select id from U_ROLE where name = '超级管理员' limit 1), '超级管理员');
