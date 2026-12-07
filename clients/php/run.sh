#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v php >/dev/null 2>&1; then
  echo "PHP n'est pas installe. Sur macOS : brew install php"
  exit 1
fi
echo "PHP client: http://localhost:8000"
exec php -S localhost:8000
