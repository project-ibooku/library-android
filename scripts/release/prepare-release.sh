#!/usr/bin/env bash
# 빌드한 APK의 서명을 확인하고 Release에 올릴 파일을 만든다. 사용법: prepare-release.sh <출력 폴더>
# 출력: ibooku-<버전>.apk, ibooku-<버전>.apk.sha256, notes.md, version.txt
set -euo pipefail

out="$1"
apk_dir="app/build/outputs/apk/release"
apk="$apk_dir/app-release.apk"

[[ -f "$apk" ]] || { echo "::error::서명된 APK가 없습니다: $apk"; exit 1; }

apksigner="$(find "${ANDROID_HOME:?}/build-tools" -name apksigner -type f | sort -V | tail -n 1)"
certs="$("$apksigner" verify --print-certs "$apk")"
echo "$certs"
if grep -q "CN=Android Debug" <<< "$certs"; then
  echo "::error::디버그 키로 서명된 APK는 배포하지 않습니다."
  exit 1
fi

metadata="$apk_dir/output-metadata.json"
version="$(jq -er '.elements[0].versionName' "$metadata")"
version_code="$(jq -er '.elements[0].versionCode' "$metadata")"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "::error::잘못된 버전 이름: $version"; exit 1; }

mkdir -p "$out"
name="ibooku-$version.apk"
cp "$apk" "$out/$name"
if command -v sha256sum > /dev/null; then
  (cd "$out" && sha256sum "$name" > "$name.sha256")
else
  (cd "$out" && shasum -a 256 "$name" > "$name.sha256")
fi
printf '%s' "$version" > "$out/version.txt"

previous="$(git describe --tags --abbrev=0 --match 'v[0-9]*' 2> /dev/null || true)"
{
  echo "## 변경 내역"
  echo
  if [[ -n "$previous" ]]; then
    echo "$previous 이후"
    echo
    git log --no-merges --pretty='- %s (%h)' "$previous..HEAD"
  else
    echo "첫 자동 릴리스 (최근 커밋 30개)"
    echo
    git log --no-merges --max-count=30 --pretty='- %s (%h)'
  fi
  echo
  echo "## 파일 정보"
  echo
  echo "- versionCode: $version_code"
  echo "- 커밋: $(git rev-parse HEAD)"
  echo "- SHA-256: \`$(cut -d ' ' -f 1 "$out/$name.sha256")\`"
} > "$out/notes.md"

echo "Release 준비 완료: $version (versionCode $version_code)"
