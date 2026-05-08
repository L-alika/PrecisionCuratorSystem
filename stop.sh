#!/bin/bash

PID=$(lsof -t -i:8000)

if [ -z "$PID" ]; then
  echo "No process found on port 8000"
  exit 1
fi

kill -15 $PID

echo "Stopped PID: $PID"