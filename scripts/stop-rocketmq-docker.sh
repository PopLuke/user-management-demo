#!/usr/bin/env bash
# 停止 Docker Compose 中的 RocketMQ
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "${ROOT_DIR}"
docker compose down
echo "RocketMQ 已停止"
