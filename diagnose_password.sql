-- 诊断密码问题
-- 1. 查看完整的用户信息
SELECT
    user_id,
    username,
    enabled,
    is_admin,
    password,
    create_by,
    create_time
FROM sys_user
WHERE username IN ('admin', 'private_test');

-- 2. 比较密码哈希是否完全相同
SELECT
    CASE
        WHEN (SELECT password FROM sys_user WHERE username = 'admin') =
             (SELECT password FROM sys_user WHERE username = 'private_test')
        THEN '密码完全相同'
        ELSE '密码不同'
    END as password_comparison;

-- 3. 查看用户缓存相关的信息
SELECT * FROM sys_users_roles WHERE user_id IN (
    SELECT user_id FROM sys_user WHERE username = 'private_test'
);

-- 4. 强制更新密码，确保与admin完全一致
UPDATE sys_user
SET password = (SELECT password FROM (SELECT password FROM sys_user WHERE username = 'admin') AS temp)
WHERE username = 'private_test';

-- 5. 确认更新结果
SELECT
    username,
    LENGTH(password) as pwd_length,
    SUBSTRING(password, 1, 30) as pwd_start,
    enabled
FROM sys_user
WHERE username IN ('admin', 'private_test');