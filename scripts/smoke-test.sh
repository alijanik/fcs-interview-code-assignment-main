#!/usr/bin/env bash
set -euo pipefail
base="${BASE_URL:-http://localhost:8080}"
for path in /q/health/live /q/health/ready /q/health /product /store /warehouse /fulfillment / /locations.html /warehouses.html /products.html /stores.html /fulfillment.html /business-guide.html /future-roadmap.html /app.js /styles.css; do
  curl --fail --silent --show-error --retry 10 --retry-connrefused --retry-delay 2 "$base$path" >/dev/null
  echo "OK $path"
done
