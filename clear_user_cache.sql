-- 清除用户缓存，让新的权限设置生效

-- 方法1：如果有Redis连接，清除相关缓存
-- (这需要在Redis中执行，或者在应用重启后自动清除)

-- 方法2：查看当前用户信息
SELECT user_id, username, enabled, is_admin
FROM sys_user
WHERE username = 'private_test';

-- 方法3：检查用户角色分配情况
SELECT
    u.username,
    u.enabled,
    COUNT(ur.role_id) as role_count
FROM sys_user u
LEFT JOIN sys_users_roles ur ON u.user_id = ur.user_id
WHERE u.username = 'private_test'
GROUP BY u.username, u.enabled;

-- 方法4：如果需要，可以为用户分配一个基本角色
-- 首先查看可用的角色
SELECT role_id, name, description, level
FROM sys_role
ORDER BY level;

-- 然后为用户分配角色（假设角色ID为2）
-- INSERT INTO sys_users_roles (user_id, role_id) VALUES (4, 2);
