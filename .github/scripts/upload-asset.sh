#!/usr/bin/env bash
# Usage: upload-asset.sh <release-id> <file>...   Uploads (replacing same-named assets) to a release by id.
set -euo pipefail
ID="$1"; shift
REPO="${GITHUB_REPOSITORY}"
for FILE in "$@"; do
  NAME=$(basename "$FILE")
  OLD=$(gh api "repos/${REPO}/releases/${ID}/assets?per_page=100" --jq ".[] | select(.name == \"${NAME}\") | .id")
  for A in $OLD; do gh api -X DELETE "repos/${REPO}/releases/assets/${A}"; done
  gh api -X POST "https://uploads.github.com/repos/${REPO}/releases/${ID}/assets?name=${NAME}" \
    -H "Content-Type: application/octet-stream" --input "$FILE" > /dev/null
  echo "Uploaded ${NAME} to release ${ID}"
done
