#!/usr/bin/env bash
# 使用 Docker Compose 启动本地 RocketMQ
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "${ROOT_DIR}"

if ! docker info >/dev/null 2>&1; then
  echo "Docker 未就绪，请先启动 Docker Desktop。"
  exit 1
fi

docker compose up -d
echo "RocketMQ 已启动，NameServer: 127.0.0.1:9876"
docker compose ps
