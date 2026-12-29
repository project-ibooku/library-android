# I Book U(아이북유) Android

도서를 검색하고, 책을 읽은 장소와 함께 후기를 남기고, 책을 소장한 주변 도서관을 찾는 Android 앱입니다.

| 로그인 | 홈 | 도서 검색 | 도서 상세 |
| --- | --- | --- | --- |
| <img src="docs/images/login.png" width="200" alt="비밀번호 입력 화면"> | <img src="docs/images/home.png" width="200" alt="홈 화면"> | <img src="docs/images/search.png" width="200" alt="도서 검색 결과 화면"> | <img src="docs/images/detail.png" width="200" alt="도서 상세 화면"> |

> 에뮬레이터(Android 13)에서 로컬 모의 서버의 예시 데이터로 실행한 화면입니다.

## 주요 기능

- **회원**: 이메일 확인, 인증코드를 이용한 회원가입, 로그인, 자동 로그인
- **도서 검색**: 연관 검색어, 최근 검색어, 도서명 검색 결과
- **도서 상세**: 도서 정보와 후기 조회, 정렬, 내용 없는 후기와 스포일러 제외
- **후기 작성**: 별점, 내용, 스포일러 여부, 책을 읽은 위치 등록
- **주변 후기**: 다른 사용자가 책을 읽은 위치와 후기를 지도에서 확인
- **도서관 찾기**: 책을 소장한 주변 도서관 확인, 도보 경로 안내

## 사용 방법

1. 이메일을 입력합니다. 가입된 이메일이면 비밀번호 입력으로, 아니면 회원가입으로 이동합니다.
2. 홈의 검색창에서 도서를 찾아 상세 화면으로 들어갑니다.
3. `도서관 찾기`로 주변 소장 도서관과 도보 경로를 보거나, `후기 작성하기`로 별점과 후기를 남깁니다.
4. 홈의 `주변 리뷰 살펴보기`에서 지도에 등록된 후기를 봅니다.

지도에서 현재 위치를 쓰려면 위치 권한을 허용해야 합니다.

## 구성

| 모듈 | 역할 |
| --- | --- |
| `app` | 애플리케이션 진입점, 매니페스트, 네이버 지도 인증, 서명과 버전 설정 |
| `presentation` | Compose 화면, ViewModel, 내비게이션 |
| `domain` | 모델, 저장소 인터페이스, 유스케이스 |
| `data` | Retrofit 서비스, 저장소 구현, 서버 주소와 API 키 |
| `core` | 공통 코드, 사용자 정보 암호화 저장 |

백엔드 서버, 도서관 정보나루(인기 대출 도서), 국립중앙도서관(연관 검색어), TMAP(도보 경로), 네이버 지도를 사용합니다.

## 빌드

JDK 17과 Android SDK(Platform 36, Build-Tools 35.0.0)가 필요합니다. 최소 지원 버전은 Android 8.0(API 26)입니다.

```sh
cp .env.example .env    # 값을 채웁니다
./gradlew assembleDebug
```

APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생깁니다. SDK 위치는 Android Studio가 만드는 `local.properties`의 `sdk.dir`이나 `ANDROID_HOME`으로 지정합니다.

테스트와 lint는 다음과 같이 실행합니다.

```sh
./gradlew testDebugUnitTest lintDebug
```

Docker로 빌드하려면 JDK와 SDK 설치 없이 다음 명령을 실행합니다.

```sh
docker compose run --rm build
```

Gradle 힙과 이미지 크기 때문에 Docker에 메모리 4GB 이상을 권장합니다. 호스트의 `local.properties`에 `sdk.dir`이 있어도 컨테이너에서는 유효하지 않으므로, 빌드가 SDK를 찾지 못하면 `sdk.dir` 줄을 지우고 `ANDROID_HOME`을 사용하세요.

## 설정

값은 **환경변수 > `local.properties` > `.env`** 순서로 읽습니다. 값이 없어도 빌드는 되지만 해당 기능은 동작하지 않습니다. `.env`와 `local.properties`는 커밋하지 않습니다.

| 이름 | 용도 | 발급 방법 |
| --- | --- | --- |
| `IBOOKU_BASE_URL` | 백엔드 서버 주소. 예: `https://api.example.com:8080/` | 직접 운영하는 백엔드 주소 |
| `NAVER_CLIENT_API_KEY_ID` | 네이버 지도 표시 | [네이버 클라우드 플랫폼](https://www.ncloud.com) 콘솔의 Maps에서 Application을 등록하고 Dynamic Map을 선택한 뒤, 인증 정보의 키 ID를 복사합니다. [공식 안내](https://navermaps.github.io/android-map-sdk/guide-ko/1.html) |
| `NARU_API_KEY` | 인기 대출 도서 | [도서관 정보나루](https://www.data4library.kr/apiUtilization)에 가입한 뒤 인증키를 신청합니다 |
| `CENTRAL_API_KEY` | 연관 검색어 | [국립중앙도서관 Open API](https://www.nl.go.kr/NL/contents/N31101010000.do)에 가입한 뒤 인증키를 신청하고 담당자 승인을 받습니다 |
| `TMAP_CLIENT_API_KEY` | 도보 경로 | [SK open API](https://openapi.sk.com)에 가입해 TMAP 상품을 신청하고, 대시보드의 앱에서 appKey를 복사합니다 |

debug 빌드는 에뮬레이터에서 로컬 서버에 연결할 수 있도록 `http://10.0.2.2`와 `http://localhost`를 허용합니다. 그 밖의 서버는 HTTPS여야 합니다.

### API 키 제한

앱에 넣은 키는 APK에서 누구나 추출할 수 있습니다. 배포하기 전에 키마다 다음을 확인하세요.

| 키 | 제한 방법 |
| --- | --- |
| 네이버 지도 | Application의 **Android 앱 패키지 이름**에 `com.project.ibu`만 등록합니다. 등록하지 않은 패키지는 인증에 실패합니다(401). 앱 서명까지 제한하는 방법은 공식 문서에서 확인되지 않으므로 사용 한도와 알림도 설정하세요 |
| 정보나루, 국립중앙도서관, TMAP | 패키지나 서명으로 제한하는 방법이 공식 안내에서 확인되지 않습니다. 앱에 넣지 말고 백엔드가 대신 호출하도록 옮기는 것이 안전합니다. 그전까지는 배포용 키를 따로 발급하고 사용량을 확인하세요 |

## APK 자동 릴리스

| 상황 | 동작 |
| --- | --- |
| Pull Request | 테스트, lint, 빌드만 실행합니다. Secrets는 사용하지 않습니다 |
| `main`에 반영 | 테스트와 빌드를 통과하면 서명된 APK를 새 [Release](../../releases)로 등록합니다 |
| 문서만 변경 | 실행하지 않습니다 |
| 수동 실행 | Actions의 `Release`에서 `main`을 선택해 실행합니다 |

Release마다 APK, SHA-256 파일, 변경 내역이 올라가며 이전 Release는 그대로 남습니다. 버전은 `1.0.<versionCode>`이고 versionCode는 매번 커집니다. 아래 Secrets가 하나라도 없으면 빠진 이름을 출력하고 Release를 만들지 않은 채 실패합니다.

### 서명 키 만들기

```sh
keytool -genkeypair -v -keystore release.jks -alias ibooku \
  -keyalg RSA -keysize 4096 -validity 10000
```

키 파일은 저장소 밖에 보관하고 비밀번호와 함께 백업하세요. 키를 잃어버리면 설치된 앱을 업데이트할 수 없습니다. 다른 키로 서명된 앱이 설치되어 있으면 삭제한 뒤 설치해야 합니다.

### Secrets 등록

저장소의 `Settings > Secrets and variables > Actions`에 등록하거나 [GitHub CLI](https://cli.github.com)를 사용합니다. 값을 생략하면 입력을 요청합니다.

```sh
base64 < release.jks | tr -d '\n' | gh secret set RELEASE_KEYSTORE_BASE64
gh secret set RELEASE_KEYSTORE_PASSWORD
gh secret set RELEASE_KEY_ALIAS
gh secret set RELEASE_KEY_PASSWORD
gh secret set IBOOKU_BASE_URL
gh secret set NAVER_CLIENT_API_KEY_ID
gh secret set NARU_API_KEY
gh secret set CENTRAL_API_KEY
gh secret set TMAP_CLIENT_API_KEY
```

`IBOOKU_BASE_URL`은 `https://`로 시작해야 합니다.

### 내려받은 APK 확인

```sh
shasum -a 256 -c ibooku-<버전>.apk.sha256
```

로컬에서 서명하려면 `RELEASE_KEYSTORE_FILE`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`를 설정하고 `./gradlew assembleRelease`를 실행합니다. 네 값이 모두 없으면 서명되지 않은 APK가 만들어집니다.

## 주요 라이브러리

| 분류 | 라이브러리 |
| --- | --- |
| 언어, 빌드 | Kotlin 1.9, Android Gradle Plugin 8, Gradle 8 |
| 화면 | Jetpack Compose, Material 3, Navigation Compose, Coil, Lottie, compose-ratingbar |
| 구조 | Hilt, Lifecycle ViewModel, Coroutines |
| 통신 | Retrofit, OkHttp, Gson, Sandwich |
| 지도 | 네이버 지도 SDK, naver-map-compose |

버전은 [`gradle/libs.versions.toml`](gradle/libs.versions.toml)에 있습니다.

## 역할

Git 이력으로 확인되는 내용입니다.

| 이름 | 작업 |
| --- | --- |
| [Yuho Lee(niaak)](https://github.com/YuhoLee) | 모듈 구조, 화면, 서버와 지도 연동 등 앱 기능 개발 |
| [한재용(rigizer)](https://github.com/rigizer) | 저장소 생성, 빌드 환경과 라이브러리 정비, 보안과 오류 수정, 자동 릴리스 |

## 글꼴 라이선스

Noto Sans CJK KR은 [SIL Open Font License 1.1](docs/licenses/NotoSansCJK-OFL.txt)에 따라 사용합니다.
