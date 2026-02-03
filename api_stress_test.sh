#!/bin/bash

# --- Configuration ---
URL="http://localhost:8080/publish"
RPS=1000
CLIENT_ID="123"

# --- Logic ---
echo "Starting HTTP API stress test..."
echo "Target: $URL at $RPS RPS"

# Ensure 'bc' is installed for floating point math
if ! command -v bc &> /dev/null; then
    echo "Error: 'bc' is not installed. Please install it (apt install bc)."
    exit 1
fi

# Calculate delay (seconds)
DELAY=$(echo "1 / $RPS" | bc -l)
COUNT=1

# Trap Ctrl+C to exit cleanly
trap "echo 'Stopping...'; exit" SIGINT SIGTERM

while true
do
  TXN_ID="API_$(date +%s%N)"
  
  # Construct JSON
  # Note: explicitly handled incrementing counter
  JSON_DATA="{\"actionType\":\"TXN\",\"clientId\":\"$CLIENT_ID\",\"txnId\":\"$TXN_ID\",\"txnAmount\":\"$COUNT\",\"txnType\":\"Credit\"}"

  # Send Request in background to try and hit RPS
  curl -s -o /dev/null -X POST "$URL" \
    -H 'Content-Type: application/json' \
    -d "$JSON_DATA" &

  ((COUNT++))
  
  # Sleep
  sleep "$DELAY"
done
