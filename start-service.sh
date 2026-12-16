#!/usr/bin/env bash
# Starts all services in the background. Keep this file in the project root.
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p logs

services=(eureka-server user-service note-service comment-service gateway)

for s in "${services[@]}"; do
    [[ -f "$s/target/$s-1.0.jar" ]] || { echo "Missing $s jar. Run: mvn clean package -DskipTests"; exit 1; }
    if pgrep -f "java -jar $s/target/$s-1\.0\.jar" >/dev/null; then
        echo "$s is already running. Run ./stop_microservice.sh first."; exit 1
    fi
done

start() {
    nohup java -jar "$1/target/$1-1.0.jar" > "logs/$1.log" 2>&1 < /dev/null &
    echo "Started $1 (PID $!), log: logs/$1.log"
}

start eureka-server
eureka_pid=$!
echo "Waiting for Eureka on port 8761..."
for i in {1..60}; do
    kill -0 "$eureka_pid" 2>/dev/null || { echo "Eureka failed, see logs/eureka-server.log"; exit 1; }
    (exec 3<>/dev/tcp/127.0.0.1/8761) 2>/dev/null && break
    [[ $i == 60 ]] && { echo "Eureka did not start within 60s"; kill "$eureka_pid"; exit 1; }
    sleep 1
done

for s in "${services[@]:1}"; do
    start "$s"
done

echo "Services launched in the background. Gateway: http://localhost:8761"
echo "Stop them with ./stop_microservice.sh"