#!/bin/bash

APP_NAME="eladmin-system-2.7.jar"
PORT=8000
LOG_FILE="log.out"

echo "🔁 Restarting $APP_NAME ..."

# 1️⃣ 找到进程
PID=$(lsof -t -i:$PORT)

# 2️⃣ 如果存在就关闭
if [ ! -z "$PID" ]; then
    echo "🛑 Stopping PID: $PID"
    kill -15 $PID
    sleep 3

    # 如果还没死就强杀
    if ps -p $PID > /dev/null 2>&1; then
        echo "⚠️ Force killing PID: $PID"
        kill -9 $PID
    fi
else
    echo "ℹ️ No running process found on port $PORT"
fi

# 3️⃣ 启动
echo "🚀 Starting application..."

nohup java -jar $APP_NAME --server.port=$PORT > $LOG_FILE 2>&1 &

echo $! > app.pid

echo "✅ Restarted successfully (PID=$(cat app.pid))"
