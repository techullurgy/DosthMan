#!/usr/bin/env bash
# Usage: ensure-release.sh <tag> <title> <target-sha>
# Makes sure exactly one draft release exists for <tag>, shared by every workflow that uploads
# assets for a branch. Safe to run concurrently: duplicates created by a race are removed.
set -euo pipefail
TAG="$1"; TITLE="$2"; SHA="$3"
REPO="${GITHUB_REPOSITORY}"

ids() {
  gh api --paginate "repos/${REPO}/releases?per_page=100" \
    --jq ".[] | select(.tag_name == \"${TAG}\") | .id" | sort -n
}

if [ -z "$(ids)" ]; then
  gh release create "$TAG" --draft --title "$TITLE" --target "$SHA" \
    --notes "Draft assets for branch \`${GITHUB_REF_NAME:-$TAG}\`, built by CI." || true
  sleep 5
fi

KEEP=$(ids | head -n1)
[ -n "$KEEP" ] || { echo "::error::Could not create a draft release for ${TAG}"; exit 1; }
for ID in $(ids | tail -n +2); do
  echo "Removing duplicate release ${ID} for ${TAG}"
  gh api -X DELETE "repos/${REPO}/releases/${ID}" || true
done
gh api -X PATCH "repos/${REPO}/releases/${KEEP}" -f name="$TITLE" -F draft=true > /dev/null
echo "release_id=${KEEP}"
