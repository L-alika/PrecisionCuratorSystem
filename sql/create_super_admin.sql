-- ========================================
-- 万能管理员账号创建脚本
-- ========================================
-- 用途：创建一个拥有所有权限的万能管理员账号
-- 账号：superadmin
-- 密码：YourStrongPasswordHere123! (可修改)
-- ========================================

-- 1. 插入万能管理员用户
-- 密码：YourStrongPasswordHere123! 的 BCrypt 加密后的哈希值
-- 用户名：superadmin
-- IS_ADMIN = 1 表示超级管理员
INSERT INTO "SYS_USER"
("USER_ID", "DEPT_ID", "USER_NAME", "NICK_NAME", "GENDER", "PHONE", "EMAIL",
 "AVATAR_NAME", "AVATAR_PATH", "PASSWORD", "IS_ADMIN", "ENABLED",
 "CREATE_BY", "UPDATE_BY", "PWD_RESET_TIME", "CREATE_TIME", "UPDATE_TIME")
VALUES
(999, 2, 'superadmin', '超级管理员', '男', '13800000000', 'superadmin@system.com',
 NULL, NULL, '$2a$10$Egp1/gvFlt7zhlXVfEFw4OfWQCGPw0ClmMcc6FjTnvXNRVf9zdMRa', 1, 1,
 'system', 'system', NULL, SYSDATE, SYSDATE);

-- 2. 分配管理员角色 (ROLE_ID = 1 通常是管理员角色)
INSERT INTO "SYS_USERS_ROLES" ("USER_ID", "ROLE_ID")
VALUES (999, 1);

-- 3. 分配岗位 (JOB_ID = 11 全栈开发)
INSERT INTO "SYS_USERS_JOBS" ("USER_ID", "JOB_ID")
VALUES (999, 11);

COMMIT;

-- ========================================
-- 使用说明：
-- 1. 账号：superadmin
-- 2. 密码：YourStrongPasswordHere123!
-- 3. 权限：拥有所有系统权限
--
-- 如果要修改密码，需要使用 BCrypt 加密：
-- 在线工具：https://bcrypt-generator.com/
-- 选择 BCrypt 10，输入密码后生成哈希值替换上面的 PASSWORD 字段
-- ========================================
