-- 修复密码问题
-- 查看现有用户的密码哈希格式
SELECT username, password, enabled FROM sys_user WHERE username = 'admin';
