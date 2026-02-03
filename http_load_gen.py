import time
import json
import requests
import threading
import argparse

# --- Config ---
URL = "http://localhost:8080/publish"
CLIENT_ID = "123"


def start_load(rps):
    RPS = rps
    print(f"Starting Python HTTP Load Generator -> {URL}")
    print(f"Target Rate: {RPS} RPS")

    # Session allows Connection Pooling (Keep-Alive)
    session = requests.Session()
    session.headers.update({"Content-Type": "application/json"})

    count = 1
    interval = 1.0 / RPS

    # Time tracking for drift correction
    start_time = time.perf_counter()

    try:
        while True:
            txn_id = f"API_{time.time_ns()}"

            payload = {
                "actionType": "TXN",
                "clientId": CLIENT_ID,
                "txnId": txn_id,
                "txnAmount": str(count),
                "txnType": "Credit",
            }

            try:
                # Using a timeout so we don't hang forever
                response = session.post(URL, json=payload, timeout=1)
                # Optional: Print status every 1000 requests to reduce I/O noise
                if count % 1000 == 0:
                    print(f"Sent {count} requests. Last Status: {response.status_code}")
            except Exception as e:
                print(f"Request failed: {e}")

            count += 1

            # Drift Correction:
            # Calculate exactly when the next request SHOULD happen
            # and sleep the difference. This compensates for execution time.
            target_time = start_time + (count * interval)
            sleep_time = target_time - time.perf_counter()

            if sleep_time > 0:
                time.sleep(sleep_time)

    except KeyboardInterrupt:
        print("\nStopping...")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Simple HTTP Load Generator")
    parser.add_argument(
        "--rps",
        type=int,
        default=500,
        help="Target Requests Per Second (RPS) (default: 500)",
    )
    args = parser.parse_args()
    start_load(args.rps)
