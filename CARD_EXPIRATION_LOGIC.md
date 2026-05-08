# 卡密到期时间逻辑说明

## 业务需求

**卡密到期时间应该在首次使用时才开始倒计时，而不是在生成时就开始计算。**

- ✅ 生成卡密：不会开始倒计时
- ✅ 首次使用（打开网址）：此时才开始24小时（或其他设定时长）倒计时
- ✅ 未使用：永远不会过期

## 修改内容

### 后端修改

**文件：** `eladmin-system/src/main/java/me/zhengjie/modules/card/service/impl/CardVerificationServiceImpl.java`

**修改位置：** `assignAvailableAccount` 方法（第227-243行）

**修改内容：**
在分配账号时，除了设置 `assignedTime`（分配时间），还会根据 `validHours`（有效时长）自动计算 `expireTime`（到期时间）。

```java
// 设置分配时间（首次使用时间）
Date assignedTime = new Date();
card.setAssignedTime(assignedTime);

// 计算并设置到期时间（首次使用时才开始倒计时）
if (card.getValidHours() != null && card.getValidHours() > 0) {
    // 计算到期时间 = 分配时间 + 有效小时数
    long expireTimeMillis = assignedTime.getTime() + (card.getValidHours().longValue() * 60 * 60 * 1000);
    card.setExpireTime(new Date(expireTimeMillis));
}
```

### 前端修改

**文件：** `eladmin-web/src/views/system/card/CardList.vue`

**修改内容：**

1. **表格列标题**：
   - "分配时间" → "首次使用时间"
   - 添加说明性文字，让用户更清楚理解

2. **表格数据显示**：
   - 未使用：显示 "未使用"
   - 未过期：显示具体到期时间
   - 已过期：显示过期时间

3. **编辑对话框**：
   - 首次使用时间：显示为禁用状态，添加提示 "首次使用卡密时自动记录"
   - 到期时间：显示为禁用状态，添加提示 "首次使用时根据'卡密时效'自动计算"

4. **生成提示**：
   - 更新批量生成对话框的提示文字，明确说明 "到期时间从首次打开网址（使用卡密）时开始计算，未使用前不会倒计时"

## 数据库字段说明

- **valid_hours**：有效时长（小时），例如：24
- **assigned_time**：首次使用时间（分配账号时间）
- **expire_time**：到期时间，计算公式：`expire_time = assigned_time + valid_hours`

## 使用示例

### 示例1：未使用的卡密
```
卡密编码：ABC123
卡密时效：24小时
首次使用时间：未使用
到期时间：首次使用后开始倒计时
```

### 示例2：使用中的卡密
```
卡密编码：ABC123
卡密时效：24小时
首次使用时间：2025-04-24 10:00
到期时间：2025-04-25 10:00
```

### 示例3：已过期的卡密
```
卡密编码：ABC123
卡密时效：24小时
首次使用时间：2025-04-23 08:00
到期时间：2025-04-24 08:00（已过期）
```

## 优势

1. **用户体验更好**：用户生成卡密后不需要担心立即开始倒计时
2. **管理更灵活**：管理员可以提前批量生成卡密备用
3. **逻辑更合理**：符合"购买后使用"的常见模式

## 测试要点

1. 生成新卡密，确认 `assigned_time` 和 `expire_time` 都为空
2. 首次使用卡密（调用 `/api/cards/verify` 接口）
3. 验证 `assigned_time` 被设置为当前时间
4. 验证 `expire_time` = `assigned_time` + `valid_hours`
5. 验证前端显示正确
6. 验证过期检查逻辑正常工作

## 修改日期

2025-04-24
