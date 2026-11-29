#!/usr/bin/env bash
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost:8080}"
EMAIL="${TEST_EMAIL:-smoke-$(date +%s)@example.com}"
PASSWORD="${TEST_PASSWORD:-TestPass123!}"

echo "[1/4] Register institution"
curl --fail-with-body -sS -X POST "$BASE_URL/api/auth/register" \
  -H 'Content-Type: application/json' \
  -d "{\"institutionName\":\"Smoke Test University\",\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}"
echo

echo "[2/4] Login and capture JWT"
TOKEN="$(curl --fail-with-body -sS -X POST "$BASE_URL/api/auth/login" \
  -H 'Content-Type: application/json' \
  -d "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}" | \
  python3 -c 'import json,sys; print(json.load(sys.stdin)["token"])')"
test -n "$TOKEN"

echo "[3/4] Submit certificate application"
APP="$(curl --fail-with-body -sS -X POST "$BASE_URL/api/applications" \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"applicantName":"Test Student","institutionName":"Smoke Test University","courseName":"B.Tech CSE"}')"
echo "$APP"

echo "[4/4] Smoke test completed. Use the returned certificateId with GET /api/verify/{certificateId}."
