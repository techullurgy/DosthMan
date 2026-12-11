#!/usr/bin/env bash
# Usage: ID=$(ensure-release.sh <tag> <title> <target-sha>)
# Prints the id of the one draft release titled <title> (creating it if needed). Shared by every workflow
# that uploads assets for a branch. Drafts are matched by title because the API reports drafts with a
# placeholder "untagged-..." tag. Safe to run concurrently: duplicates created by a race are removed.
set -euo pipefail
TAG="$1"; TITLE="$2"; SHA="$3"
REPO="${GITHUB_REPOSITORY}"

ids() {
  gh api --paginate "repos/${REPO}/releases?per_page=100" \
    --jq ".[] | select(.draft and .name == \"${TITLE}\") | .id" | sort -n
}

if [ -z "$(ids)" ]; then
  gh api -X POST "repos/${REPO}/releases" -f tag_name="$TAG" -f name="$TITLE" \
    -f target_commitish="$SHA" -F draft=true \
    -f body="Draft assets for \`${TITLE#DosthMan }\`, built by CI." > /dev/null
  sleep 8   # let a concurrent creator finish so the de-duplication below sees both
fi

KEEP=$(ids | head -n1)
[ -n "$KEEP" ] || { echo "::error::Could not create a draft release for ${TITLE}" >&2; exit 1; }
for ID in $(ids | tail -n +2); do
  echo "Removing duplicate draft ${ID} for ${TITLE}" >&2
  gh api -X DELETE "repos/${REPO}/releases/${ID}" >&2 || true
done
echo "$KEEP"
