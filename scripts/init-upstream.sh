#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

source <(grep -E '^(upstreamRepo|upstreamRef)=' gradle.properties)

if [ -d Configurate/.git ]; then
  echo "Updating existing Configurate clone..."
  git -C Configurate fetch --tags origin
else
  echo "Cloning $upstreamRepo ..."
  git clone "$upstreamRepo" Configurate
fi

git -C Configurate checkout -B upstream "$upstreamRef"
echo "Upstream pinned at $upstreamRef"