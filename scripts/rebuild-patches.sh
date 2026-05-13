#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

mkdir -p patches
rm -f patches/*.patch

git -C Configurate format-patch \
    --no-stat --no-numbered --zero-commit --full-index \
    -N -o ../patches upstream..HEAD

echo "Patches rebuilt in $ROOT/patches"