#!/bin/bash

APP_NAME="eladmin-system-2.7.jar"
PORT=8000

echo "📊 Checking status of $APP_NAME ..."

# 1️⃣ 通过端口查进程
PID=$(lsof -t -i:$PORT)

if [ -z "$PID" ]; then
    echo "❌ Not running (no process on port $PORT)"
    exit 0
fi

# 2️⃣ 判断进程是否真的存在
if ps -p $PID > /dev/null 2>&1; then
    echo "✅ Running"
    echo "PID: $PID"
    echo "Port: $PORT"

    # 3️⃣ 显示进程详情（可选）
    echo ""
    echo "📌 Process detail:"
    ps -fp $PID
else
    echo "⚠️ PID file exists but process not running"
fi