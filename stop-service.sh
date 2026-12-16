#!/usr/bin/env bash
# Stops the services (gateway first, Eureka last).
for s in gateway comment-service note-service user-service eureka-server; do
    pattern="java -jar $s/target/$s-1\.0\.jar"
    if ! pkill -f "$pattern"; then
        echo "$s is not running"
        continue
    fi
    for _ in {1..15}; do
        pgrep -f "$pattern" >/dev/null || break
        sleep 1
    done
    pkill -9 -f "$pattern" && echo "$s force killed" || echo "$s stopped"
done
