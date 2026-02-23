#!/usr/bin/env bash
# seed-quotes.sh — Populate the quotes API with semi-realistic data
#
# Usage:
#   ./scripts/seed-quotes.sh [COUNT] [BASE_URL] [CONCURRENCY]
#
#   COUNT       Number of quotes to create  (default: 1000)
#   BASE_URL    API base URL                (default: http://localhost:8080)
#   CONCURRENCY Parallel workers            (default: 10)
#
# Examples:
#   ./scripts/seed-quotes.sh
#   ./scripts/seed-quotes.sh 5000 http://localhost:8080 20
#   ./scripts/seed-quotes.sh 500  https://staging.example.com 5

set -euo pipefail

COUNT="${1:-1000}"
BASE_URL="${2:-http://localhost:8080}"
CONCURRENCY="${3:-10}"

COVERAGE_TYPES=("Health" "Car" "Life" "Travel" "Home" "Business")
PROVIDER_IDS=(1 2 3)

post_quote() {
  local coverage="${COVERAGE_TYPES[$((RANDOM % ${#COVERAGE_TYPES[@]}))]}"
  local provider="${PROVIDER_IDS[$((RANDOM % ${#PROVIDER_IDS[@]}))]}"
  # Price between 100.00 and 9999.99
  local price
  price=$(awk -v min=100 -v max=9999 'BEGIN { srand(); printf "%.2f", min + rand() * (max - min) }')

  curl -sf -X POST "${BASE_URL}/quotes" \
    -H "Content-Type: application/json" \
    -d "{\"coverageType\":\"${coverage}\",\"price\":${price},\"providerId\":${provider}}" \
    > /dev/null
}

export -f post_quote
export BASE_URL COVERAGE_TYPES PROVIDER_IDS

echo "Seeding ${COUNT} quotes to ${BASE_URL} with concurrency=${CONCURRENCY}..."
echo "Coverage types: ${COVERAGE_TYPES[*]}"
echo "Provider IDs:   ${PROVIDER_IDS[*]}"
echo ""

START=$(date +%s)

# Use GNU parallel if available, otherwise fall back to xargs -P
if command -v parallel &> /dev/null; then
  seq 1 "${COUNT}" | parallel -j "${CONCURRENCY}" --bar post_quote
else
  seq 1 "${COUNT}" | xargs -P "${CONCURRENCY}" -I{} bash -c 'post_quote'
fi

END=$(date +%s)
ELAPSED=$((END - START))

echo ""
echo "Done. ${COUNT} quotes created in ${ELAPSED}s."
echo ""
echo "Verify:"
echo "  curl -s ${BASE_URL}/quotes/aggregate | python3 -m json.tool"
echo "  curl -s '${BASE_URL}/quotes?page=0&size=5' | python3 -m json.tool"
