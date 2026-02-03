#!/bin/bash

# --- Configuration ---
BROKER="localhost"
PORT="1883"
USERNAME="thor"
PASSWORD="thor"
TOPIC="devices/in/TXN/123"
RPS=1000

# --- Logic ---
echo "Starting MQTT Publish stress test..."

if ! command -v mosquitto_pub &> /dev/null; then
    echo "Error: 'mosquitto_pub' not installed."
    exit 1
fi

DELAY=$(echo "1 / $RPS" | bc -l)
COUNT=1

trap "echo 'Stopping...'; exit" SIGINT SIGTERM

while true
do
  echo "Publishing on topic : $TOPIC"
  TXN_ID="TXN_$(date +%s%N)"
  
  # Removed duplicate actionType, used counter
  MESSAGE="{\"actionType\":\"TXN\",\"clientId\":\"123\",\"txnId\":\"$TXN_ID\",\"txnType\":\"Credit\",\"txnAmount\":\"$COUNT\"}"

  # Publish
  mosquitto_pub -h "$BROKER" -p "$PORT" -t "$TOPIC" -m "$MESSAGE" -u "$USERNAME" -P "$PASSWORD" &

  ((COUNT++))
  sleep "$DELAY"
done
