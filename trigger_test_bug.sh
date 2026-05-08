#!/bin/bash

################################################################################
# 测试Bug触发脚本
# 功能：快速触发各种测试Bug，方便压力测试
# 使用：./trigger_test_bug.sh [类型] [次数]
################################################################################

# 配置
SERVER_URL="http://localhost:8000"

# API端点
MEMORY_LEAK_API="${SERVER_URL}/api/test-bug/memory-leak"
THREAD_LEAK_API="${SERVER_URL}/api/test-bug/thread-leak"
TRIGGER_ALL_API="${SERVER_URL}/api/test-bug/trigger-all"
COMBO_TEST_API="${SERVER_URL}/api/test-bug/combination-test"
STATS_API="${SERVER_URL}/api/test-bug/stats"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
MAGENTA='\033[0;35m'
NC='\033[0m'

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

print_menu() {
    echo -e "${MAGENTA}$1${NC}"
}

# 检查应用是否运行
check_app_running() {
    if ! curl -s --connect-timeout 5 "${SERVER_URL}" > /dev/null 2>&1; then
        print_error "应用未运行或无法连接到 ${SERVER_URL}"
        print_info "请先启动应用：./start.sh"
        exit 1
    fi
}

# 获取统计信息
show_stats() {
    print_step "获取当前统计信息..."
    local response
    response=$(curl -s "${STATS_API}")
    echo ""
    echo "$response" | python -m json.tool 2>/dev/null || echo "$response"
}

# 触发内存泄漏
trigger_memory_leak() {
    local times=$1
    print_step "触发内存泄漏测试 ($times 次)..."
    for ((i=1; i<=times; i++)); do
        curl -s -X POST "${MEMORY_LEAK_API}" > /dev/null
        echo -n "."
        if [ $((i % 10)) -eq 0 ]; then
            echo " $i"
        fi
    done
    echo ""
    print_info "已完成 $times 次内存泄漏触发"
}

# 触发线程泄漏
trigger_thread_leak() {
    local times=$1
    print_step "触发线程泄漏测试 ($times 次)..."
    for ((i=1; i<=times; i++)); do
        curl -s -X POST "${THREAD_LEAK_API}" > /dev/null
        echo -n "."
        if [ $((i % 5)) -eq 0 ]; then
            echo " $i"
        fi
    done
    echo ""
    print_info "已完成 $times 次线程泄漏触发"
}

# 批量触发所有
trigger_all() {
    local times=$1
    print_step "批量触发所有启用的测试Bug ($times 轮)..."
    curl -s -X POST "${TRIGGER_ALL_API}?times=${times}" \
        -H "Content-Type: application/json" | python -m json.tool 2>/dev/null
}

# 组合测试
trigger_combo() {
    local requests=$1
    print_step "执行组合测试（模拟 $requests 个请求）..."
    curl -s -X POST "${COMBO_TEST_API}?requestCount=${requests}" \
        -H "Content-Type: application/json" | python -m json.tool 2>/dev/null
}

# 显示菜单
show_menu_ui() {
    clear
    echo "======================================"
    echo "      测试Bug触发工具"
    echo "======================================"
    echo ""
    print_menu "  1. 内存泄漏测试"
    print_menu "  2. 线程泄漏测试"
    print_menu "  3. 批量触发所有Bug"
    print_menu "  4. 组合测试（推荐）"
    print_menu "  5. 查看统计信息"
    print_menu "  6. 清理所有数据"
    print_menu "  0. 退出"
    echo "======================================"
    echo ""
}

# 主函数
main() {
    local mode=$1
    local param=$2

    # 如果有命令行参数，直接执行
    if [ -n "$mode" ]; then
        check_app_running

        case $mode in
            1|memory|memory-leak)
                trigger_memory_leak ${param:-1}
                ;;
            2|thread|thread-leak)
                trigger_thread_leak ${param:-1}
                ;;
            3|all)
                trigger_all ${param:-1}
                ;;
            4|combo|combination)
                trigger_combo ${param:-100}
                ;;
            5|stats)
                show_stats
                ;;
            *)
                echo "使用方法："
                echo "  $0 [类型] [次数]"
                echo ""
                echo "类型："
                echo "  1|memory-leak     - 内存泄漏"
                echo "  2|thread-leak     - 线程泄漏"
                echo "  3|all             - 批量触发所有"
                echo "  4|combo           - 组合测试"
                echo "  5|stats           - 查看统计"
                echo ""
                echo "示例："
                echo "  $0 memory-leak 10    # 触发10次内存泄漏"
                echo "  $0 combo 500         # 组合测试500个请求"
                echo "  $0 stats             # 查看统计"
                exit 1
                ;;
        esac

        echo ""
        print_info "执行完成！"
        print_info "使用 ./cleanup_test_bugs.sh 清理测试数据"
        exit 0
    fi

    # 交互式菜单
    while true; do
        show_menu_ui
        read -p "请选择操作 [0-9]: " choice

        check_app_running

        case $choice in
            1)
                read -p "触发次数: " times
                trigger_memory_leak ${times:-1}
                read -p "按回车继续..."
                ;;
            2)
                read -p "触发次数: " times
                trigger_thread_leak ${times:-1}
                read -p "按回车继续..."
                ;;
            3)
                read -p "触发轮数: " times
                trigger_all ${times:-1}
                read -p "按回车继续..."
                ;;
            4)
                read -p "请求数量: " requests
                trigger_combo ${requests:-100}
                read -p "按回车继续..."
                ;;
            5)
                show_stats
                read -p "按回车继续..."
                ;;
            6)
                ./cleanup_test_bugs.sh
                read -p "按回车继续..."
                ;;
            0)
                print_info "退出"
                exit 0
                ;;
            *)
                print_error "无效选择"
                sleep 1
                ;;
        esac
    done
}

# 执行主函数
main "$@"
