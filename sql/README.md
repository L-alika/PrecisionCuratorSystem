# 数据库初始化脚本执行指南

## 📋 脚本说明

本文件夹包含达梦数据库的初始化脚本，按数字顺序执行即可完成完整的数据库初始化。

## 🚀 执行顺序

### 首次安装

**按以下顺序依次执行：**

1. **01_eladmin_system_tables.sql**
   - 创建eladmin系统基础表（用户、角色、菜单、权限等）
   - 包含系统初始化数据
   - **执行时机：** 首次安装或重新初始化系统

2. **04_create_card_system_tables.sql**
   - 创建卡密接码系统表（分组、账号、卡密、验证日志）
   - 包含测试数据
   - **执行时机：** 在执行完第1步后

### 清理重装

**如果需要清理数据库重新开始：**

1. **03_drop_card_system_tables.sql**
   - 删除卡密接码系统相关表
   - **执行时机：** 清理卡密系统数据时

2. **02_drop_eladmin_tables.sql**
   - 删除eladmin系统基础表
   - **执行时机：** 完全重装系统时

然后按"首次安装"顺序重新执行。

## 📝 完整执行流程

```bash
# 1. 首次安装
mysql -u your_user -p your_database < 01_eladmin_system_tables.sql
mysql -u your_user -p your_database < 04_create_card_system_tables.sql

# 2. 如果需要清理重装
mysql -u your_user -p your_database < 03_drop_card_system_tables.sql
mysql -u your_user -p your_database < 02_drop_eladmin_tables.sql
# 然后重新执行首次安装步骤
```

## 📊 系统表结构

### eladmin系统基础表 (01_)
- **SYS_USER** - 用户表
- **SYS_ROLE** - 角色表
- **SYS_MENU** - 菜单表
- **SYS_DEPT** - 部门表
- **SYS_JOB** - 岗位表
- **SYS_LOG** - 系统日志表
- **SYS_DICT** - 字典表
- **SYS_CONFIG** - 系统配置表
- **QRTZ_*** - Quartz定时任务表
- 其他系统关联表...

### 卡密接码系统表 (04_)
- **SYS_GROUP** - 分组管理表
- **SYS_ACCOUNT** - 账号管理表
- **SYS_CARD** - 卡密管理表
- **SYS_VERIFICATION_LOG** - 验证码日志表

## 🔐 测试账号

系统初始化后包含以下测试数据：

**eladmin系统：**
- 管理员账号：`admin` / 密码需要自行设置
- 测试账号：`test` / `123456`

**卡密接码系统：**
- 测试卡密：`CARD-TEST001` (10次使用权限)
- 测试卡密：`CARD-TEST002` (5次使用权限)
- 分配手机号：`13800138000`, `13800138001`

## ⚠️ 重要注意事项

1. **执行顺序必须正确**，否则会因为外键约束导致失败
2. **清理脚本会删除数据**，请谨慎操作
3. **生产环境请删除或修改测试数据**
4. 确保数据库连接信息正确

## 💾 数据库要求

- **数据库类型：** 达梦数据库 (DM DB)
- **字符集：** UTF-8
- **表命名规范：** 大写表名
- **字段类型：** 使用DM兼容的数据类型

## 🔧 故障排除

### 问题1：外键约束错误
**解决：** 按正确顺序执行，先删除依赖表，再删除主表

### 问题2：表已存在错误
**解决：** 先执行清理脚本(02_和03_)，再重新创建

### 问题3：权限不足
**解决：** 确保数据库用户有CREATE、DROP、INSERT权限

### 问题4：大小写敏感问题
**说明：** 所有表名和字段名都已统一为大写，避免达梦数据库的大小写敏感问题

## ✅ 验证清单

执行完成后，请确认：

- [ ] 所有表名都是大写
- [ ] eladmin核心表存在：SYS_USER, SYS_LOG, SYS_ROLE, SYS_MENU, SYS_DEPT
- [ ] 卡密系统表存在：SYS_GROUP, SYS_ACCOUNT, SYS_CARD, SYS_VERIFICATION_LOG
- [ ] 可以查询数据：`SELECT COUNT(*) FROM "SYS_USER"`
- [ ] 应用可以正常启动
- [ ] 应用可以正常登录
- [ ] 日志可以正常写入

## 📞 技术支持

如遇到问题，请检查：
1. 数据库连接是否正常
2. 用户权限是否足够
3. SQL脚本执行顺序是否正确
4. 达梦数据库版本是否兼容

---

**创建时间：** 2026-04-09
**系统版本：** eladmin + 卡密接码系统
**数据库：** 达梦数据库 (DM)
