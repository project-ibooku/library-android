#!/usr/bin/env bash
# Release 빌드에 필요한 값이 모두 있는지 확인하고, 없으면 이름만 출력하며 실패한다.
set -euo pipefail

required=(
  RELEASE_KEYSTORE_BASE64
  RELEASE_KEYSTORE_PASSWORD
  RELEASE_KEY_ALIAS
  RELEASE_KEY_PASSWORD
  IBOOKU_BASE_URL
  NAVER_CLIENT_API_KEY_ID
  NARU_API_KEY
  CENTRAL_API_KEY
  TMAP_CLIENT_API_KEY
)

missing=()
for name in "${required[@]}"; do
  [[ -n "${!name:-}" ]] || missing+=("$name")
done

if (( ${#missing[@]} > 0 )); then
  echo "::error::등록되지 않은 GitHub Secrets: ${missing[*]}"
  echo "README의 'APK 자동 릴리스' 항목을 참고해 등록한 뒤 다시 실행하세요." >&2
  exit 1
fi

if [[ "$IBOOKU_BASE_URL" != https://* ]]; then
  echo "::error::IBOOKU_BASE_URL은 https:// 로 시작해야 합니다."
  exit 1
fi
