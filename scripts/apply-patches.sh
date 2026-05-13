#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

[ -d Configurate/.git ] || ./scripts/init-upstream.sh

cd Configurate

# Check if ref exists
source <(grep -E '^upstreamRef=' ../gradle.properties)
if ! git rev-parse --verify --quiet "$upstreamRef^{commit}" >/dev/null; then
  echo "ERROR: ref '$ref' does not exist in upstream."
  echo "Available tags (last 10):"
  git tag --sort=-creatordate | head -n 10
  exit 1
fi

git checkout -B surf "$upstreamRef"

if compgen -G "../patches/*.patch" > /dev/null; then
  echo "Applying patches..."
  git am --3way --keep-cr ../patches/*.patch
else
  echo "No patches to apply."
fi