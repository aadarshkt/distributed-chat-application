import time
import json
import paho.mqtt.client as mqtt
import argparse

# --- Config ---
BROKER = "localhost"
PORT = 1883
USERNAME = "thor"
PASSWORD = "thor"
TOPIC = "devices/in/TXN/123"


def start_mqtt_load(rps):
    RPS = rps
    client = mqtt.Client(client_id="python-stress-pub")
    client.username_pw_set(USERNAME, PASSWORD)

    print(f"Connecting to MQTT Broker {BROKER}:{PORT}...")
    try:
        client.connect(BROKER, PORT, 60)
        client.loop_start()  # Starts a background thread for network handling
    except Exception as e:
        print(f"Failed to connect: {e}")
        return

    print(f"Starting Publish to {TOPIC} at {RPS} RPS")

    count = 1
    interval = 1.0 / RPS
    start_time = time.perf_counter()

    try:
        while True:
            txn_id = f"TXN_{time.time_ns()}"

            payload = {
                "actionType": "TXN",
                "clientId": "123",
                "txnId": txn_id,
                "txnType": "Credit",
                "txnAmount": str(count),
            }

            # Publish message
            infot = client.publish(TOPIC, json.dumps(payload))

            # Optional: Check if publish queue is full
            if infot.rc != mqtt.MQTT_ERR_SUCCESS:
                print("Warning: Publish queue full or error")

            count += 1

            # Drift Correction Sleep
            target_time = start_time + (count * interval)
            sleep_time = target_time - time.perf_counter()

            if sleep_time > 0:
                time.sleep(sleep_time)

            if count % 1000 == 0:
                print(f"Published {count} messages...")

    except KeyboardInterrupt:
        print("\nStopping...")
        client.loop_stop()
        client.disconnect()


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Simple MQTT Load generator")
    parser.add_argument(
        "--rps",
        type=int,
        default=500,
        help="Target Requests Per Second (RPS) (default: 500)",
    )
    args = parser.parse_args()
    start_mqtt_load(args.rps)
