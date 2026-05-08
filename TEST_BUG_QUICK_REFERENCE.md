# 测试Bug功能 - 快速参考

## ⚠️ 性能影响说明

是的，**启用这些测试Bug会导致系统变卡和资源消耗**！这正是它们的特征。

### 各种Bug的资源消耗情况

| Bug类型 | CPU | 内存 | 磁盘 | 线程数 | 影响速度 |
|---------|-----|------|------|--------|---------|
| **内存泄漏** | 低 | 🔴严重 | 无 | 无 | 慢速积累 |
| **线程泄漏** | 中 | 低 | 无 | 🔴严重 | 中速积累 |
| **CPU泄漏** | 🔴严重 | 低 | 无 | 低 | **立即显现** |

## 🔒 安全保护措施

我已经添加了**自动停止机制**，防止测试环境完全崩溃：

### 1. 内存泄漏
- **上限**: 100,000条缓存
- **警告**: 80,000条时开始警告
- **后果**: 达到上限后自动停止添加

### 2. 线程泄漏
- **上限**: 100个线程
- **警告**: 80个时开始警告
- **后果**: 达到上限后停止创建新线程

## 🛠️ 清理方法

### 方法1：通过API清理（推荐）

```bash
# 清理所有测试数据，无需重启
curl -X POST http://localhost:8000/api/test-bug/cleanup \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 方法2：重启应用

```bash
# 应用关闭时会自动清理所有资源
./stop.sh
./start.sh
```

### 方法3：修改配置后重启

在 `application.yml` 中：
```yaml
test-bug:
  enabled: false  # 关闭所有测试Bug
```

然后重启应用。

## 📊 监控建议

使用以下命令监控系统状态：

```bash
# 1. 查看内存使用
jstat -gcutil <pid> 1000 10

# 2. 查看线程数
jstack <pid> | grep "java.lang.Thread.State" | wc -l

# 3. 查看CPU使用
top -p <pid>

# 4. 获取测试Bug统计
curl http://localhost:8000/api/test-bug/stats \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 🎯 推荐的测试配置

### 轻度测试（学习目的）
```yaml
test-bug:
  enabled: true
  memory-leak:
    enabled: true
    data-size-kb: 1        # 只分配1KB
  thread-leak:
    enabled: false
  cpu-leak:
    enabled: false
```

### 中度测试（压力测试）
```yaml
test-bug:
  enabled: true
  memory-leak:
    enabled: true
    data-size-kb: 10       # 10KB
  thread-leak:
    enabled: true
    threads-per-request: 1
```

### 重度测试（极限测试）
```yaml
test-bug:
  enabled: true
  memory-leak:
    enabled: true
    data-size-kb: 50       # 50KB
  thread-leak:
    enabled: true
    threads-per-request: 5  # 每次创建5个线程
```

**⚠️ 不建议同时启用 CPU泄漏（cpu-leak）**，它会立即让系统变慢！

## 🚨 紧急情况处理

### 系统已经卡死？

1. **强制清理**（如果还能响应API）：
   ```bash
   curl -X POST http://localhost:8000/api/test-bug/cleanup
   ```

2. **强制重启**：
   ```bash
   ./stop.sh
   # 等待几秒
   ./start.sh
   ```

3. **手动杀进程**（如果无法正常关闭）：
   ```bash
   # 查找Java进程
   ps -ef | grep java

   # 强制杀死
   kill -9 <pid>
   ```

## 📝 日志监控

应用会输出警告日志，密切关注：

```
⚠️ 内存泄漏：缓存条目数 = 1000, 占用内存约 = 9 MB
⚠️ 线程泄漏：已泄漏线程数 = 15
🚨 内存泄漏即将达到上限（85000/100000）
🚨 线程泄漏即将达到上限（90/100）
🚨 内存泄漏已达安全上限（100000条），已自动停止
```

## 💡 最佳实践

1. **小步快跑**：少量多次触发，观察系统反应
2. **实时监控**：同时打开监控工具和日志
3. **及时清理**：测试完成后立即调用清理API
4. **记录数据**：记录不同负载下的系统表现
5. **备用方案**：准备紧急重启脚本

## ⏱️ 预期崩溃时间（参考）

基于测试配置和系统资源：

| 配置 | 预计影响时间 |
|------|------------|
| 轻度配置（1KB/次）| 几小时到几天 |
| 中度配置（10KB/次）| 1-2小时 |
| 重度配置（50KB/次）| 10-30分钟 |
| CPU泄漏 | **立即卡顿** |

*具体时间取决于你的系统资源配置*

## 🔧 故障排查

### 问题：清理API返回403
**解决**：确保你的用户有 `test-bug:trigger` 权限

### 问题：清理后内存没释放
**解决**：等待JVM自动GC，或手动触发 `System.gc()`

### 问题：线程无法中断
**解决**：重启应用，强制终止进程

### 问题：达到上限后还想继续测试
**解决**：先清理数据，再继续测试

## 📚 相关文档

- 详细使用说明：`TEST_BUG_USAGE.md`
- 权限配置：`sql/test_bug_permissions.sql`

---

**总结**：是的，会让系统变卡！这是预期行为。我已经添加了安全限制，确保测试环境不会完全崩溃。建议使用轻度配置开始测试，随时监控并通过API清理。
