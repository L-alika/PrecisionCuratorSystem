#!/bin/bash
# 数据库初始化执行脚本
# 使用方法: ./install.sh [数据库用户] [数据库密码] [数据库名]

DB_USER=${1:-root}
DB_PASS=${2:-}
DB_NAME=${3:-eladmin}

echo "========================================"
echo "   达梦数据库初始化脚本"
echo "========================================"
echo ""

# 检查参数
if [ -z "$DB_PASS" ]; then
    echo "使用方法: $0 [用户名] [密码] [数据库名]"
    echo "示例: $0 root password eladmin"
    exit 1
fi

echo "数据库信息:"
echo "  用户名: $DB_USER"
echo "  数据库: $DB_NAME"
echo ""

# 执行顺序
echo "开始执行初始化脚本..."
echo ""

echo "[1/2] 创建eladmin系统基础表..."
mysql -u "$DB_USER" -p"$DB_PASS" "$DB_NAME" < 01_eladmin_system_tables.sql
if [ $? -eq 0 ]; then
    echo "✅ eladmin系统表创建成功"
else
    echo "❌ eladmin系统表创建失败"
    exit 1
fi

echo ""
echo "[2/2] 创建卡密接码系统表..."
mysql -u "$DB_USER" -p"$DB_PASS" "$DB_NAME" < 04_create_card_system_tables.sql
if [ $? -eq 0 ]; then
    echo "✅ 卡密接码系统表创建成功"
else
    echo "❌ 卡密接码系统表创建失败"
    exit 1
fi

echo ""
echo "========================================"
echo "   数据库初始化完成！"
echo "========================================"
echo ""
echo "测试账号信息:"
echo "  eladmin管理员: admin / (请自行设置密码)"
echo "  测试账号: test / 123456"
echo ""
echo "卡密测试数据:"
echo "  CARD-TEST001 (10次使用权限)"
echo "  CARD-TEST002 (5次使用权限)"
echo ""
