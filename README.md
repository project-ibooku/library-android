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

앱은 백엔드 서버와 네이버 지도에 연결합니다. 도서관 정보나루(인기 대출 도서), 국립중앙도서관(연관 검색어), TMAP(도보 경로)은 백엔드가 대신 호출하므로 앱에는 해당 API 키가 없습니다.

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

Docker로 빌드하면 JDK와 SDK를 설치하지 않아도 됩니다. Docker 플러그인(`docker compose`)과 단독 설치(`docker-compose`) 중 설치된 명령을 사용하세요.

```sh
docker compose run --rm build     # 플러그인
docker-compose run --rm build     # 단독 설치
```

- Docker에 할당한 메모리는 **6GB 이상**을 권장합니다. Gradle 힙만 2GB이고 Kotlin 컴파일러가 따로 메모리를 쓰므로 2GB에서는 빌드를 마칠 수 없습니다.
- 이미지는 x86_64용입니다. Apple Silicon에서는 에뮬레이션으로 실행되어 많이 느리므로 직접 빌드하는 편이 빠릅니다.
- 호스트의 `local.properties`에 `sdk.dir`이 있으면 컨테이너가 SDK를 찾지 못할 수 있습니다. 이때는 `sdk.dir` 줄을 지우고 `ANDROID_HOME`을 사용하세요.

## 설정

값은 **환경변수 > `local.properties` > `.env`** 순서로 읽습니다. 값이 없어도 빌드는 되지만 해당 기능은 동작하지 않습니다. `.env`와 `local.properties`는 커밋하지 않습니다.

| 이름 | 용도 | 발급 방법 |
| --- | --- | --- |
| `IBOOKU_BASE_URL` | 백엔드 서버 주소. 예: `https://api.example.com:8080/` | 직접 운영하는 백엔드 주소 |
| `NAVER_CLIENT_API_KEY_ID` | 네이버 지도 표시 | [네이버 클라우드 플랫폼](https://www.ncloud.com) 콘솔의 Maps에서 Application을 등록하고 Dynamic Map을 선택한 뒤, 인증 정보의 키 ID를 복사합니다. [공식 안내](https://navermaps.github.io/android-map-sdk/guide-ko/1.html) |

debug 빌드는 에뮬레이터에서 로컬 서버에 연결할 수 있도록 `http://10.0.2.2`와 `http://localhost`를 허용합니다. 그 밖의 서버는 HTTPS여야 합니다.

### 백엔드 요구 사항

다음 API를 제공하는 백엔드가 **먼저 배포되어 있어야** 합니다. 이전 버전의 백엔드에 연결하면 연관 검색어, 인기 대출 도서, 도보 경로가 표시되지 않고 후기를 등록할 수 없습니다.

| API | 기능 |
| --- | --- |
| `GET /external/keywords` | 연관 검색어 |
| `GET /external/popular-books` | 인기 대출 도서 |
| `POST /external/pedestrian-route` | 도보 경로 |
| `POST /user/login`의 `accessToken`, `expiresIn` | 로그인한 사용자로 후기 등록 |

로그인 토큰은 기기에 저장하지 않고 앱이 실행되는 동안만 보관하며, `/review/*` 요청에만 `Authorization: Bearer`로 보냅니다. 토큰이 만료되면 작성 중인 후기를 유지한 채 다시 로그인하도록 안내합니다.

정보나루, 국립중앙도서관, TMAP 키는 백엔드에 설정합니다. 이전에 `local.properties`에 적은 `NARU_API_KEY`, `CENTRAL_API_KEY`, `TMAP_CLIENT_API_KEY`는 더 이상 읽지 않으므로 지워도 됩니다.

### 네이버 지도 키 제한

앱에 넣은 네이버 지도 키 ID는 APK에서 누구나 추출할 수 있습니다. 배포하기 전에 Application의 **Android 앱 패키지 이름**에 `com.project.ibu`만 등록하세요. 등록하지 않은 패키지는 인증에 실패합니다(401). 앱 서명까지 제한하는 방법은 공식 문서에서 확인되지 않으므로 사용 한도와 알림도 설정하세요.

## APK 자동 릴리스

| 상황 | 동작 |
| --- | --- |
| Pull Request | 테스트, lint, 빌드만 실행합니다. Secrets는 사용하지 않습니다 |
| `main`에 반영 | 테스트와 빌드를 실행합니다. `RELEASE_ENABLED`가 `true`이면 서명된 APK를 새 [Release](../../releases)로 등록합니다 |
| 문서만 변경 | 실행하지 않습니다 |
| 수동 실행 | Actions의 `Release`에서 `main`을 선택해 실행합니다 |

Release마다 APK, SHA-256 파일, 변경 내역이 올라가며 이전 Release는 그대로 남습니다. 버전은 `1.0.<versionCode>`이고 versionCode는 매번 커집니다.

### Release 켜기

Release는 기본적으로 꺼져 있습니다. 배포할 서버와 아래 Secrets를 준비한 뒤 저장소 변수 `RELEASE_ENABLED`를 `true`로 설정하세요. 값이 `true`가 아니면 Release 단계를 건너뛰며 실패로 표시하지 않습니다.

```sh
gh variable set RELEASE_ENABLED --body true
```

켠 상태에서 Secrets가 하나라도 없으면 빠진 이름을 출력하고 Release를 만들지 않은 채 실패합니다.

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
