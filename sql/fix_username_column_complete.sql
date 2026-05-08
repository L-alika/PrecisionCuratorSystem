-- ========================================
-- 完整修复 USERNAME 列名问题
-- ========================================
-- 执行说明：
-- 1. 先在达梦数据库中执行此脚本修改表结构
-- 2. 重启应用程序
-- ========================================

-- 1. 修改 SYS_USER 表的 USERNAME 列为 USER_NAME
ALTER TABLE "SYS_USER" RENAME COLUMN "USERNAME" TO "USER_NAME";

-- 2. 验证修改结果
SELECT "USER_ID", "USER_NAME", "NICK_NAME" FROM "SYS_USER" WHERE "USER_ID" = 1;

-- 3. 提交事务
COMMIT;

-- 说明：
-- 此脚本将 SYS_USER 表的 USERNAME 列重命名为 USER_NAME
-- 原因：USERNAME 是达梦数据库的保留字，导致 SQL 解析错误
-- 影响范围：
--   - User.java 实体类已更新
--   - UserRepository.java 的原生查询已更新
--   - SQL 脚本文件已更新
