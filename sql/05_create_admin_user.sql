-- =====================================================
-- 快速创建默认管理员用户
--
-- 执行说明：
-- 1. 在达梦数据库工具中执行此脚本
-- 2. 如果用户已存在，可以先删除再创建
-- =====================================================

-- 检查并创建默认管理员用户
MERGE INTO "SYS_USER" ("USER_ID", "DEPT_ID", "USER_NAME", "NICK_NAME", "GENDER", "PHONE", "EMAIL",
    "PASSWORD", "IS_ADMIN", "ENABLED", "CREATE_BY", "UPDATE_BY", "CREATE_TIME", "UPDATE_TIME")
VALUES (1, 2, 'admin', '管理员', '男', '18888888888', 'admin@example.com',
    '$2a$10$Egp1/gvFlt7zhlXVfEFw4OfWQCGPw0ClmMcc6FjTnvXNRVf9zdMRa', 1, 1, 'system', 'system',
    SYSDATE, SYSDATE);

-- 提交事务
COMMIT;

-- 验证用户创建成功
SELECT "USER_ID", "USER_NAME", "NICK_NAME", "ENABLED" FROM "SYS_USER" WHERE "USER_NAME" = 'admin';

-- 如果需要创建测试用户，可以执行以下语句：
-- MERGE INTO "SYS_USER" ("USER_ID", "DEPT_ID", "USERNAME", "NICK_NAME", "GENDER", "PHONE", "EMAIL",
--     "PASSWORD", "IS_ADMIN", "ENABLED", "CREATE_BY", "UPDATE_BY", "CREATE_TIME", "UPDATE_TIME")
-- VALUES (2, 7, 'test', '测试', '男', '19999999999', 'test@example.com',
--     '$2a$10$4XcyudOYTSz6fue6KFNMHeUQnCX5jbBQypLEnGk1PmekXt5c95JcK', 0, 1, 'admin', 'admin',
--     SYSDATE, SYSDATE);
-- COMMIT;

-- 说明：
-- 用户名: admin
-- 密码: 123456 (BCrypt加密后的密文)
-- 管理员权限: 是
-- 状态: 启用
