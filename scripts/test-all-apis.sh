#!/usr/bin/env bash
# 全部接口联调脚本（第十一步）
set -euo pipefail

BASE="http://localhost:8080"
PASS=0
FAIL=0

assert_contains() {
  local name="$1"
  local body="$2"
  local expect="$3"
  if echo "$body" | grep -q "$expect"; then
    echo "[PASS] $name"
    PASS=$((PASS + 1))
  else
    echo "[FAIL] $name"
    echo "       expect contains: $expect"
    echo "       actual: $body"
    FAIL=$((FAIL + 1))
  fi
}

echo "======== 1. 无 Token 访问受保护接口 ========"
R=$(curl -s "$BASE/user/ping")
assert_contains "无Token访问ping应拦截" "$R" "未登录"

echo "======== 2. 注册 ========"
UNAME="test_$(date +%s)"
R=$(curl -s -X POST "$BASE/user/register" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$UNAME\",\"password\":\"123456\",\"nickname\":\"测试用户\"}")
assert_contains "注册成功" "$R" "注册成功"

R=$(curl -s -X POST "$BASE/user/register" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$UNAME\",\"password\":\"123456\",\"nickname\":\"测试用户\"}")
assert_contains "用户名重复应失败" "$R" "用户名已存在"

echo "======== 3. 登录 ========"
R=$(curl -s -X POST "$BASE/user/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$UNAME\",\"password\":\"123456\"}")
assert_contains "登录成功返回token" "$R" "token"
TOKEN=$(echo "$R" | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['token'])")
AUTH="Authorization: $TOKEN"

echo "======== 4. 登录后 CRUD ========"
R=$(curl -s "$BASE/user/ping" -H "$AUTH")
assert_contains "ping" "$R" "ok"

R=$(curl -s "$BASE/user/list?limit=5" -H "$AUTH")
assert_contains "list" "$R" "\"code\":0"
# 取刚注册用户的 id
USER_ID=$(echo "$R" | python3 -c "import sys,json; d=json.load(sys.stdin)['data']; print(next(u['id'] for u in d if u['username']=='$UNAME'))")

R=$(curl -s "$BASE/user/$USER_ID" -H "$AUTH")
assert_contains "按id查询" "$R" "$UNAME"

R=$(curl -s -X PUT "$BASE/user" -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"id\":$USER_ID,\"nickname\":\"新昵称\"}")
assert_contains "修改昵称" "$R" "修改成功"

R=$(curl -s "$BASE/user/$USER_ID" -H "$AUTH")
assert_contains "昵称已更新" "$R" "新昵称"

echo "======== 5. Redis Hash ========"
R=$(curl -s -X POST "$BASE/redis/hash/test" -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"userId\":\"$USER_ID\",\"username\":\"$UNAME\",\"nickname\":\"新昵称\"}")
assert_contains "Hash写入读回" "$R" "$UNAME"

R=$(curl -s "$BASE/redis/hash/$USER_ID" -H "$AUTH")
assert_contains "Hash查询" "$R" "新昵称"

echo "======== 6. Redisson 抢券 ========"
R=$(curl -s -X POST "$BASE/coupon/test" -H "$AUTH")
assert_contains "抢券" "$R" "抢优惠券成功"

echo "======== 7. RocketMQ ========"
R=$(curl -s -X POST "$BASE/message/send" -H "$AUTH")
assert_contains "发消息" "$R" "消息已发送"

echo "======== 8. 事务回滚演示 ========"
R=$(curl -s -X POST "$BASE/user/tx-demo" -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"username":"tx_should_not_exist","password":"1","nickname":"n"}')
assert_contains "事务回滚抛错" "$R" "事务已回滚"

echo "======== 9. 无效 Token ========"
R=$(curl -s "$BASE/user/ping" -H "Authorization: bad-token")
assert_contains "无效Token" "$R" "Token无效"

echo "======== 10. 删除用户 ========"
R=$(curl -s -X DELETE "$BASE/user/$USER_ID" -H "$AUTH")
assert_contains "删除成功" "$R" "删除成功"
R=$(curl -s "$BASE/user/$USER_ID" -H "$AUTH")
assert_contains "删除后查询应失败" "$R" "用户不存在"

echo
echo "======== 结果: PASS=$PASS FAIL=$FAIL ========"
if [ "$FAIL" -ne 0 ]; then
  exit 1
fi
