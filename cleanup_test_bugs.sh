#!/bin/bash

################################################################################
# 测试Bug数据清理脚本
# 功能：一键清理所有测试Bug产生的数据，无需重启应用
# 使用：./cleanup_test_bugs.sh
################################################################################

# 配置
SERVER_URL="http://localhost:8000"
CLEANUP_API="${SERVER_URL}/api/test-bug/cleanup"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# 检查应用是否运行
check_app_running() {
    print_step "检查应用状态..."
    if ! curl -s --connect-timeout 5 "${SERVER_URL}" > /dev/null 2>&1; then
        print_error "应用未运行或无法连接到 ${SERVER_URL}"
        print_info "请先启动应用：./start.sh"
        exit 1
    fi
    print_info "应用运行正常 ✓"
}

# 执行清理
do_cleanup() {
    print_step "执行清理操作..."

    local response
    response=$(curl -s -X POST "${CLEANUP_API}" \
        -H "Content-Type: application/json")

    # 检查响应
    if echo "$response" | grep -q "测试数据清理完成"; then
        print_info "清理成功！✓"
        echo ""
        echo "详细统计信息："
        echo "$response" | python -m json.tool 2>/dev/null || echo "$response"
        return 0
    elif echo "$response" | grep -q "此接口需要认证"; then
        print_error "认证失败"
        echo ""
        echo "请在配置文件中启用无需认证模式："
        echo "  文件：eladmin-system/src/main/resources/config/application.yml"
        echo "  配置：test-bug.allow-cleanup-without-auth: true"
        echo ""
        echo "然后重启应用："
        echo "  ./restart.sh"
        return 1
    else
        print_error "清理失败"
        echo "$response"
        return 1
    fi
}

# 主函数
main() {
    clear
    echo "======================================"
    echo "   测试Bug数据清理工具"
    echo "======================================"
    echo ""

    # 检查应用
    check_app_running

    echo ""

    # 执行清理
    do_cleanup
    local result=$?

    echo ""
    echo "======================================"

    if [ $result -eq 0 ]; then
        echo ""
        print_info "✓ 清理完成！系统资源已释放"
        print_info "✓ 内存和线程相关测试数据已清理"
        print_info "✓ JVM已建议执行GC"
        echo ""
        print_info "如需继续测试，可以再次触发测试Bug"
        print_info "使用 ./trigger_test_bug.sh 脚本快速触发"
    fi

    echo ""
}

# 执行主函数
main
