#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
bundle="$(mktemp -d ./out/bundle.XXXXXX)"
mkdir -p "$bundle/out" "$bundle/scripts" out/release
cp out/app.jar "$bundle/out/"
cp scripts/run.sh "$bundle/scripts/"
tar -czf out/release/kotlinbaza.tar.gz -C "$bundle" .
