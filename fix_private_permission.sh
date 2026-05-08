#!/bin/bash

# =====================================================
# 修复 private 用户权限问题 - 部署脚本
# =====================================================

echo "🔧 开始修复 private 用户权限问题..."
echo ""

# 1. 编译项目
echo "📦 正在编译项目..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ 编译失败！"
    exit 1
fi

echo "✅ 编译成功！"
echo ""

# 2. 停止服务
echo "🛑 正在停止服务..."
./stop.sh
sleep 3

# 3. 备份旧文件
echo "💾 正在备份旧文件..."
if [ -f "eladmin-system-2.7.jar" ]; then
    cp eladmin-system-2.7.jar eladmin-system-2.7.jar.backup.$(date +%Y%m%d_%H%M%S)
fi

# 4. 部署新文件
echo "🚀 正在部署新文件..."
cp eladmin-system/target/eladmin-system-2.7.jar ./

# 5. 启动服务
echo "▶️  正在启动服务..."
./start.sh

# 6. 等待服务启动
echo "⏳ 等待服务启动..."
sleep 10

# 7. 检查服务状态
echo "🔍 检查服务状态..."
./status.sh

echo ""
echo "✅ 修复完成！"
echo ""
echo "📝 修复内容："
echo "   - private 用户现在可以访问账号管理模块"
echo "   - private 用户现在可以访问分组管理模块"
echo "   - private 用户现在可以访问卡密管理模块"
echo "   - 管理员现在看不到 private 用户创建的数据（数据隔离）"
echo ""
echo "🧪 测试步骤："
echo "   1. 使用 private_test 用户登录"
echo "   2. 访问账号管理模块"
echo "   3. 测试增删改查功能"
echo ""
