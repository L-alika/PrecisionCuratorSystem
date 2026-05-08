-- 修复private_test用户密码问题
-- 直接复制admin的完整密码哈希

-- 1. 查看admin用户的完整密码哈希
SELECT username, password FROM sys_user WHERE username = 'admin';

-- 2. 查看private_test用户的密码哈希
SELECT username, password FROM sys_user WHERE username = 'private_test';

-- 3. 确保两个用户的密码完全相同
UPDATE sys_user
SET password = (SELECT password FROM (SELECT password FROM sys_user WHERE username = 'admin') AS tmp)
WHERE username = 'private_test';

-- 4. 验证更新结果
SELECT username,
       LENGTH(password) as pwd_length,
       SUBSTRING(password, 1, 30) as pwd_prefix,
       enabled
FROM sys_user
WHERE username IN ('admin', 'private_test');