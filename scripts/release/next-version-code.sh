#!/usr/bin/env bash
# 다음 versionCode를 출력한다. 사용법: next-version-code.sh <워크플로 실행 번호>
# 실행 번호가 초기화되거나 같은 실행을 다시 돌려도 이전 Release보다 항상 커야 한다.
set -euo pipefail

run_number="$1"
[[ "$run_number" =~ ^[0-9]+$ ]] || { echo "실행 번호가 숫자가 아닙니다." >&2; exit 1; }

latest="$(git tag --list 'v*' | sed -nE 's/^v[0-9]+\.[0-9]+\.([0-9]+)$/\1/p' | sort -n | tail -n 1)"
latest="${latest:-1}" # 태그가 없으면 자동 릴리스 이전에 쓰던 versionCode 1을 기준으로 한다.

if (( run_number > latest )); then
  echo "$run_number"
else
  echo "$((latest + 1))"
fi
