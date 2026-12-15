<div align="center">

# 🍢 도전! 분식왕

**손님 주문 받고 · 요리하고 · 서빙하고 · 치우고!**<br>
Java 소켓으로 만든 1인/2인 실시간 분식집 운영 게임

> 실행 절차는 4절, 음식 이미지·폰트 적용 화면은 2절을 참고합니다. 이전 `docs/screenshots/` 이미지는 초기 화면 시안입니다.

![Java](https://img.shields.io/badge/Java-21+-D83A2B?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-F08A24)
![Socket](https://img.shields.io/badge/Network-TCP%20Socket-4C9A2A)
![Status](https://img.shields.io/badge/status-MVP-FFC93C)

<img src="docs/screenshots/game_2p.png" width="820" alt="경쟁 모드 게임 화면">

<sub>한성대학교 컴퓨터공학부 네트워크 프로그래밍 텀프로젝트 · 팀 <b>회사랑</b> (이주흔, 문차민)</sub>

</div>

---

## 목차

1. [게임 소개](#1-게임-소개)
2. [스크린샷](#2-스크린샷)
3. [게임 방법](#3-게임-방법)
4. [빠른 시작](#4-빠른-시작)
5. [설정 파일과 Git 제외 파일](#5-설정-파일과-git-제외-파일)
6. [프로젝트 구조](#6-프로젝트-구조)
7. [전체 구조와 흐름](#7-전체-구조와-흐름)
8. [밸런스 조절하기](#8-밸런스-조절하기)
9. [MVP 범위와 앞으로 할 일](#9-mvp-범위와-앞으로-할-일)
10. [팀과 사용한 자료](#10-팀과-사용한-자료)

---

## 1. 게임 소개

동네 분식집 사장님이 되어 제한 시간(3분) 동안 손님을 최대한 만족시키는 게임입니다.
손님은 입구에서 줄을 서고, 빈 테이블에 앉아 주문하고, 음식을 받으면 먹고 떠납니다.
사장님은 주문을 받고, 부엌에서 요리하고, 서빙하고, 손님이 남긴 빈 그릇을 치워 골드를 얻습니다.

| 모드 | 설명 |
|---|---|
| **혼자 하기 (1P)** | 내 식당 하나를 운영하며 최고 기록에 도전합니다. |
| **경쟁 하기 (2P)** | 두 노트북이 서버에 접속해 각자 식당을 운영합니다. 화면을 반으로 나눠 상대 식당이 실시간으로 보이며, 두 식당에는 **똑같은 순서의 손님**이 와서 실력으로만 승부가 납니다. |

**승리 기준(2P)**: 손님 만족도가 높은 쪽이 이깁니다. 만족도가 같으면 판매한 메뉴 수가 많은 쪽, 그것도 같으면 무승부입니다.

이 게임의 핵심 구조는 **"서버 1개 + 클라이언트 2개"** 입니다. 서버가 시간, 손님, 점수, 승패를 모두 계산하고, 클라이언트는 플레이어의 행동을 서버에 보내고 서버가 알려 준 상태를 화면에 그립니다.

---

## 2. 스크린샷

> 현재 Java2D 게임 화면의 음식은 새로 생성한 독립 PNG 5종을 사용합니다. 아래 첫 이미지는 실제 클라이언트의 화면 미리보기 상태(가상 서버 값), 둘째 이미지는 로컬 소켓 서버에 접속한 1P 시작 화면입니다. 두 화면 모두 실제 Swing 렌더링을 캡처했으며 별도 최종 디자인 승인본을 뜻하지 않습니다.

| 음식 상태 미리보기 | 로컬 소켓 1P 실행 |
|:---:|:---:|
| <img src="docs/screenshots/food-menu-current.png" width="400"> | <img src="docs/screenshots/food-game-socket-1p.png" width="400"> |

> 아래는 초기 기획 스크린샷이며 현재 조작·그래픽과 차이가 있습니다. 화면 흐름은 [연결형 HTML 미리보기](notes/a10-release-preview.html)에서도 볼 수 있습니다. HTML은 시연 자료이며 소켓 게임 실행 캡처가 아닙니다.

| 시작 화면 | 경쟁 모드 대기실 |
|:---:|:---:|
| <img src="docs/screenshots/title.png" width="400"> | <img src="docs/screenshots/lobby.png" width="400"> |
| **혼자 하기 (1P)** | **시작 카운트다운** |
| <img src="docs/screenshots/game_1p.png" width="400"> | <img src="docs/screenshots/countdown.png" width="400"> |
| **초기 부엌 시안: 현재는 조리대 앞에서 SPACE** | **초기 조리 중 시안** |
| <img src="docs/screenshots/kitchen.png" width="400"> | <img src="docs/screenshots/kitchen_cooking.png" width="400"> |
| **요리 완료** | **결과 화면** |
| <img src="docs/screenshots/kitchen_done.png" width="400"> | <img src="docs/screenshots/result.png" width="400"> |

---

## 3. 게임 방법

### 3-1. 영업 흐름

```mermaid
flowchart LR
    A([손님 입구 도착<br/>인내심 바 시작]) --> B{빈 테이블?}
    B -- 없음 --> A2[입구에서 대기<br/>최대 3명] --> B
    B -- 있음 --> C[테이블에 착석<br/>말풍선 '주문!']
    C -- "SPACE: 주문 받기" --> D[음식 기다림<br/>말풍선에 메뉴 표시]
    D -- "부엌에서 요리 후<br/>SPACE: 서빙" --> E[식사 중 5초<br/>인내심 바 사라짐]
    E --> F[빈 그릇 + 골드 남기고 떠남<br/>다른 손님 착석 불가]
    F -- "SPACE: 치우기<br/>골드 획득" --> G([테이블 비움])
    C -. 인내심 0 .-> X([화내며 떠남<br/>만족도 0점])
    D -. 인내심 0 .-> X
    A2 -. 인내심 0 .-> X
```

1. **주문 받기**: 손님이 앉은 테이블(말풍선 "주문!")에 다가가 `SPACE`를 누르면 주문을 받습니다. 말풍선에 주문한 메뉴가 나타납니다.
2. **조리·픽업**: 메뉴 조리대 앞에서 `SPACE`로 조리를 시작합니다. 다른 조리대는 동시에 사용할 수 있습니다. 완성 음식은 조리대에 남고, 빈손이 있을 때 `SPACE`로 집으면 그 조리대에서 다시 조리할 수 있습니다.
3. **서빙**: 양손에 음식이나 그릇을 하나씩 들 수 있습니다. 주문 테이블 앞에서 `SPACE`를 누르면 한 손에 든 음식 중 주문과 맞는 음식이 자동으로 서빙됩니다.
4. **치우기**: 빈손이 있을 때 `SPACE`로 식사를 마친 테이블의 그릇을 집습니다. 즉시 골드를 받고 다음 손님이 앉을 수 있습니다. 설거지통에서 `SPACE`를 누르면 양손의 빈 그릇을 한 번에 내려놓습니다. 음식은 폐기 위치에서 버립니다. 한 손에만 음식이 있으면 바로 버리고, 양손 모두 음식이면 `←`/`→`로 버릴 손을 고릅니다.

> 캐릭터 머리 위에 "SPACE 서빙하기"처럼 **지금 스페이스를 누르면 무슨 일이 일어나는지** 안내가 뜹니다. 손이 닿는 테이블과 부엌은 노란 테두리로 반짝입니다.

### 3-2. 조작법

| 키 / 마우스 | 동작 |
|---|---|
| `←` `↑` `↓` `→` 또는 `W` `A` `S` `D` | 캐릭터 이동 |
| `SPACE` | 가까운 곳에 따라 **주문 받기 · 조리 · 픽업 · 서빙 · 그릇 집기** |
| `SPACE` (설거지통 앞) | 양손의 빈 그릇 내려놓기 |
| `SPACE` (부엌의 폐기 표시 앞) | 들고 있던 음식 버리기 |
| `←` `→` 또는 `A` `D` (손 선택 중) | 왼손 / 오른손 고르기. `SPACE`는 선택 취소 |
| `B` | 골드 상점 열기 / 닫기 (영업 중, 상점을 연 채로 이동 가능) |
| `P` | (1P) 일시정지 / 계속 |
| `ESC` | 영업에서 나와 타이틀로 돌아가기 |
| `H` 또는 화면의 상대 식당 버튼 | (2P) 상대 식당 숨기기 / 보기 |
| 마우스 클릭 또는 `Tab`으로 이동 후 `SPACE` | 시작 화면 · 대기실 · 결과 화면의 버튼 |

### 3-3. 손님과 인내심

- 손님은 **입구에 도착한 순간**부터 머리 위에 인내심 바가 생깁니다.
- 바는 하나이며, 자리를 기다릴 때, 주문을 기다릴 때, 음식을 기다릴 때 **계속 줄어듭니다**. 음식을 받으면 바가 사라집니다.
- 바 색깔과 손님 표정이 함께 변합니다: 초록(웃음) → 노랑(무표정) → 빨강(화남).
- 바가 0이 되면 손님은 화를 내며 떠나고 만족도 0점으로 기록됩니다.
- 입구 대기줄(최대 3명)이 꽉 찬 상태에서 새 손님이 오면 그냥 지나갑니다.

### 3-4. 메뉴와 점수

| 메뉴 | 조리 시간 | 기본 가격 |
|---|---|---|
| 떡볶이 | 4초 | 30G |
| 김밥 | 3초 | 25G |
| 순대 | 5초 | 35G |
| 튀김 | 6초 | 40G |
| 어묵 | 3초 | 20G |

- **골드** = 기본 가격 + 기본 가격 × 0.5 × (서빙 순간 남은 인내심 비율). 빨리 서빙할수록 팁이 많습니다. 골드는 테이블을 치울 때 들어옵니다.
- **손님 만족도** = 떠난 손님들 점수의 평균. 서빙받은 손님은 서빙 순간 남은 인내심(%)이 점수가 되고, 화나서 떠난 손님은 0점입니다.
- 상단 표시줄에는 **골드, 다녀간 손님 수(화나서 떠난 손님 포함), 판매한 메뉴 수, 만족도, 남은 시간**이 표시됩니다.

### 3-5. 단계와 VIP 손님

영업 시간이 지날수록 단계가 올라가고, 단계가 바뀌면 화면에 "N단계!" 안내가 뜹니다. 2P에서는 두 식당이 같은 시각에 같은 단계가 됩니다.

| 단계 | 시작 시각 | 주문 메뉴 | 손님 간격 | VIP 확률 |
|---|---|---|---|---|
| 1 | 0초 | 3종(떡볶이, 김밥, 순대) | 5~8초 | 0% |
| 2 | 60초 | 4종(+튀김) | 4~7초 | 15% |
| 3 | 120초 | 5종(+어묵) | 3~5초 | 25% |

- **VIP 손님**: 인내심이 일반 손님의 60%(27초)로 짧고, 가격이 2배입니다(팁은 같은 방식으로 추가).

### 3-6. 골드 상점

영업 중 `B`로 상점을 엽니다. 가격은 현재 단계에서 다음 단계로 올리는 값이며, 구매 가능 여부와 골드 차감은 서버가 판단합니다.

| 강화 | 단계별 가격 | 효과 |
|---|---|---|
| 이동 속도 | 40G → 80G → 120G | 단계마다 이동 속도 +15% |
| 요리 속도 | 50G → 100G → 150G | 단계마다 조리 시간 -15% |
| 테이블 추가 | 80G → 160G | 단계마다 테이블 1개 추가(최대 6개) |

---

## 4. 빠른 시작

### 4-1. 준비물

- **JDK 21 이상**. Windows PowerShell에서 `java -version`, `javac -version`, `jar --version`을 확인합니다. `build-jar.cmd`는 `JAVA_HOME`이 있으면 그 JDK의 `javac.exe`와 `jar.exe`를 사용하고, 없으면 PATH를 사용합니다. Java 11/17로는 빌드·실행할 수 없습니다.
- JAR을 만드는 PC에는 JDK가 필요합니다. 만들어진 JAR만 실행하는 PC에는 Java 21 이상 런타임이 필요합니다. 외부 라이브러리와 빌드 도구는 필요 없습니다.
- 기본 포트는 TCP `9999`입니다. `config.properties`와 개인용 `config.local.properties`는 **실행한 폴더**에서 읽으며, 파일이 없어도 기본값(`127.0.0.1:9999`)으로 실행됩니다. PNG는 JAR 내부 클래스패스에서 읽습니다.

### 4-2. 내려받기와 빌드

```bash
git clone https://github.com/juheunee/bunsik-tycoon.git
cd bunsik-tycoon
```

Windows PowerShell에서 저장소 루트로 이동한 뒤 실행합니다. 현재 PATH가 오래된 Java를 가리키면 아래 첫 줄처럼 설치된 JDK 21 이상의 경로를 지정합니다. `JAVA_HOME`에는 `bin`의 **부모 폴더**를 입력합니다.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr' # 예시: 실제 설치 경로로 변경
.\build-jar.cmd
```

결과물은 `out\bunsik-tycoon.jar`입니다. `run-server.cmd`와 `run-client.cmd`는 스크립트 위치에서 JAR을 찾으므로 다른 폴더에서 실행해도 됩니다. 설정 파일은 현재 작업 폴더에서 읽습니다. macOS 또는 Linux에서 개발 빌드할 때는 다음을 사용합니다.

```bash
mkdir -p out
find BunsikTycoon/src -name '*.java' > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
mkdir -p out/emoticons
cp BunsikTycoon/resources/emoticons/*.png out/emoticons/
mkdir -p out/sprites
cp BunsikTycoon/resources/sprites/*.png out/sprites/
mkdir -p out/fonts out/food
cp BunsikTycoon/resources/fonts/DOSMyungjo.ttf out/fonts/
cp BunsikTycoon/resources/food/*.png out/food/
```

Windows PowerShell 창을 세 개 열고 각 창에서 저장소 루트로 이동해 아래 명령을 하나씩 실행합니다. PATH의 Java가 21 미만이면 각 창에서 위의 `JAVA_HOME`을 설정합니다.

```powershell
.\run-server.cmd   # 창 1: 서버 관리 창에서 포트 9999 확인 후 '서버 시작' 클릭
.\run-client.cmd   # 창 2: 첫 번째 클라이언트
.\run-client.cmd   # 창 3: 두 번째 클라이언트(2P 시험용)
```

스크립트 없이 실행할 수도 있습니다: `java -cp out\bunsik-tycoon.jar bunsik.server.ServerMain`(서버), `java -jar out\bunsik-tycoon.jar`(클라이언트). 서버와 클라이언트의 진입점은 각각 `bunsik.server.ServerMain`, `bunsik.client.ClientMain`입니다. JAR에는 `emoticons/*.png`, `sprites/*.png`, `food/*.png`, `fonts/DOSMyungjo.ttf`가 포함됩니다. 서버 관리 창의 **서버 시작**을 누르기 전에는 접속되지 않습니다.

### 4-3. 혼자 하기 (노트북 1대)

1. `run-server.cmd`를 실행해 서버 창에서 **서버 시작**을 누릅니다.
2. `run-client.cmd`를 실행하고, 닉네임을 입력합니다. 서버 IP를 `127.0.0.1`, 포트를 `9999`로 맞춘 뒤 **혼자 하기 (1P)**를 누릅니다. 3초 카운트다운이 끝나면 이동과 `SPACE` 상호작용을 할 수 있습니다.

### 4-4. 경쟁 하기 (노트북 2대)

```mermaid
flowchart LR
    subgraph A["A 노트북"]
        S[서버<br/>ServerMain]
        CA[클라이언트 A<br/>localhost로 접속]
    end
    subgraph B["B 노트북"]
        CB[클라이언트 B<br/>A의 IP로 접속]
    end
    CA <--> S
    CB <-- "같은 와이파이 · 핫스팟" --> S
```

1. **A 노트북**에서 서버를 실행합니다. 서버 창 아래 노란 카드에 **다른 노트북에서 입력할 서버 IP** 1개가 표시됩니다(무선 어댑터 우선, 169.254.x.x와 가상 어댑터 주소 제외).
2. A 노트북에서 클라이언트를 실행하고, 서버 IP `localhost`로 **경쟁 하기**를 누릅니다.
3. **B 노트북**에서 클라이언트를 실행하고, 서버 IP에 1번에서 본 A의 IP(예: `192.168.0.12`)를 입력한 뒤 **경쟁 하기**를 누릅니다.
4. 대기실에서 두 사람 모두 **준비**를 누르면 3초 카운트다운 후 시작합니다.
5. 결과 화면에서 **대기실로**를 누르면 접속을 유지한 채 돌아갑니다. 두 사람이 다시 준비하면 다음 경기가 시작됩니다.

> 노트북 1대로 시험할 때는 위처럼 클라이언트를 두 개 띄우고 둘 다 `127.0.0.1:9999`로 접속하면 됩니다. 두 노트북 검증은 별도 실제 기기 시험이 필요합니다.

### 4-5. IDE에서 실행하기

**IntelliJ IDEA**
1. `File > Open`으로 저장소 폴더를 엽니다.
2. `File > Project Structure > Project`에서 SDK를 21 이상으로 맞추고, `Modules`에서 `BunsikTycoon/src` 폴더를 **Sources**로 지정합니다.
3. `bunsik.server.ServerMain`과 `bunsik.client.ClientMain`을 각각 실행합니다.
4. 실행 설정(Run Configuration)의 **Working directory를 저장소 최상위 폴더**로 설정하면 공유 설정 파일을 읽습니다. 다른 폴더에서도 기본값으로 실행되며, 해당 폴더의 설정 파일이 있으면 그 값을 읽습니다. 클라이언트를 두 개 띄우려면 `Modify options > Allow multiple instances`를 켭니다.

**Eclipse**
1. `File > New > Java Project`에서 `Use default location`을 끄고 저장소 폴더를 고릅니다(JDK 21 이상).
2. `BunsikTycoon/src`와 `BunsikTycoon/resources`가 모두 소스 폴더로 잡혔는지 확인합니다. 기존 `BunsikTycoon/.classpath`에는 두 경로가 등록되어 있습니다. 새 프로젝트를 직접 만들었다면 `Build Path > Use as Source Folder`로 `resources`를 추가하세요.
3. 위 두 클래스를 `Run As > Java Application`으로 실행합니다. `resources`가 빠지면 기본 글꼴과 코드 그림으로 실행되므로, 확정된 글꼴과 음식 그림을 보려면 클래스패스를 확인하세요.

### 4-6. 연결이 안 될 때

| 증상 | 확인할 것 |
|---|---|
| "서버에 연결할 수 없어요" | 서버가 켜져 있는지, IP와 포트가 맞는지 확인합니다. |
| 같은 노트북에서는 되는데 다른 노트북에서 안 됨 | 서버 노트북 **방화벽**에서 Java를 허용합니다(Windows는 첫 실행 때 뜨는 허용 창에서 "개인 네트워크"를 체크). |
| 학교 와이파이에서만 안 됨 | 학교 와이파이는 기기끼리 통신을 막아 둔 경우가 많습니다. **휴대폰 핫스팟**에 두 노트북을 연결해 보세요. |
| "포트가 이미 사용 중" | 서버가 이미 켜져 있거나 다른 프로그램이 쓰는 중입니다. 서버 창에서 다른 포트를 입력해 시작하고 클라이언트도 같은 포트로 맞춥니다. |
| `invalid target release: 21`, `UnsupportedClassVersionError` | 빌드 또는 실행에 Java 21 미만이 선택됐습니다. `java -version`, `javac -version`, `jar --version`, `JAVA_HOME`을 확인하세요. |
| `Unable to access jarfile` / `ClassNotFoundException` | 먼저 `build-jar.cmd`를 실행해 `out\bunsik-tycoon.jar`가 있는지 확인하고, 저장소 루트에서 명령을 실행하거나 `run-*.cmd`를 사용하세요. |
| 이모티콘·손님 걷기 그림이 없음 | JAR에 `emoticons/`와 `sprites/`가 들어 있는지 `jar tf out\bunsik-tycoon.jar`로 확인하고 다시 빌드하세요. 누락 시 일부 그림은 코드 그림 또는 문자로 대체됩니다. |

---

## 5. 설정 파일과 Git 제외 파일

### 5-1. 설정 파일 (`.env` 대신)

Java에는 `.env`를 쓰는 관례가 없어서, 같은 역할을 **두 개의 properties 파일**로 나눴습니다. 프로그램은 실행한 폴더에서 아래 순서로 읽고, 뒤의 값이 앞의 값을 덮어씁니다.

| 파일 | Git | 용도 |
|---|---|---|
| `config.properties` | 올림 | 팀 공용 기본값(포트 9999, `127.0.0.1`) |
| `config.local.properties` | **제외** | 내 노트북 전용 값(예: B 노트북이 접속할 A의 IP) |

`config.local.properties.example`을 복사해 이름을 `config.local.properties`로 바꿔 쓰면 됩니다. 비밀번호 같은 민감한 정보는 없지만, 사람마다 다른 IP가 공용 파일에 섞여 서로의 설정을 덮어쓰는 일을 막기 위해 분리했습니다.

```properties
# config.properties
server.host=127.0.0.1
server.port=9999
client.connectTimeoutMs=5000
```

### 5-2. `.gitignore`에 넣은 것

| 항목 | 이유 |
|---|---|
| `out/`, `*.class` | 빌드하면 언제든 다시 생기는 결과물(JAR도 `out/` 안에 생성) |
| `.idea/`, `*.iml`, `.vscode/`, `.project`, `.classpath`, `.settings/`, `/.metadata/` | 사람마다 다른 IDE 설정. 올리면 서로 충돌함 |
| `config.local.properties` | 개인 설정(`.env` 역할) |
| `logs/` | 서버 실행 기록(`server-날짜.log`)과 게임 결과(`results.csv`) |
| `/notes/` | 개인 작업 메모 |

---

## 6. 프로젝트 구조

```text
bunsik-tycoon/
├─ BunsikTycoon/src/bunsik/
│  ├─ common/          ← 서버와 클라이언트가 함께 쓰는 "계약서"
│  │  ├─ MessageType.java
│  │  ├─ Message.java
│  │  ├─ StoreSnapshot.java
│  │  ├─ StoreInfo.java
│  │  ├─ Menu.java
│  │  ├─ TableState.java
│  │  ├─ GameConfig.java
│  │  ├─ DifficultyConfig.java
│  │  ├─ UpgradeType.java
│  │  ├─ StoreLayout.java
│  │  ├─ ChatMessages.java
│  │  └─ AppConfig.java
│  ├─ server/          ← 서버: 관리자 창, 접속 관리, 대기실, 게임 진행, 로그
│  │  ├─ ServerMain.java
│  │  ├─ ServerFrame.java
│  │  ├─ ServerLogger.java
│  │  ├─ GameServer.java
│  │  ├─ ClientHandler.java
│  │  ├─ VersusLobby.java
│  │  ├─ GameRoom.java
│  │  └─ game/         ← 게임 규칙 (화면·소켓을 모르는 순수 자바)
│  │     ├─ Store.java
│  │     ├─ Customer.java
│  │     ├─ Table.java
│  │     ├─ Chef.java
│  │     └─ CustomerSchedule.java
│  └─ client/          ← 클라이언트: 통신 + 화면
│     ├─ ClientMain.java
│     ├─ NetworkClient.java
│     ├─ ui/           ← 화면과 입력 처리
│     │  ├─ ShopPanel.java
│     │  ├─ GameFrame.java
│     │  ├─ TitlePanel.java
│     │  ├─ LobbyPanel.java
│     │  ├─ GamePanel.java
│     │  ├─ KitchenOverlay.java
│     │  ├─ ResultPanel.java
│     │  └─ UiKit.java
│     └─ render/       ← 그림 그리기 (나중에 이미지로 교체할 곳)
│        ├─ StoreRenderer.java
│        └─ Sprites.java
├─ BunsikTycoon/resources/ ← 실행 리소스(글꼴, 음식, 손님 걷기, 이모티콘 PNG)
├─ BunsikTycoon/test/  ← 자동 테스트(`~Test` 클래스, CI에서 모두 실행)
├─ .github/workflows/ci.yml ← PR과 main 병합 시 빌드, 테스트
├─ docs/screenshots/   ← README 이미지
├─ config.properties   ← 공용 설정
├─ config.local.properties.example
├─ verify-foundation.cmd
├─ verify-game.cmd
└─ .gitignore
```

### 6-1. 파일별 역할

**`common` · 공통 (양쪽이 같은 정의를 써야 어긋나지 않는 것들)**

| 파일 | 역할 |
|---|---|
| `MessageType.java` | 주고받는 메시지 종류 목록과 각 메시지의 값 순서. 두 사람 작업의 계약서이므로 바꿀 때는 반드시 합의합니다. |
| `Message.java` | 메시지 한 줄을 만들고(`encode`) 해석하는(`parse`) 전담 클래스. 값 안의 구분자 `\|`를 다른 글자로 바꿔 메시지가 깨지는 것을 막습니다. |
| `StoreSnapshot.java` | 식당 하나의 "지금 상태" 전체(시간·점수·캐릭터·테이블·대기줄)와, 이를 STATE 메시지로 바꾸고 되돌리는 코드. |
| `Menu.java` | 메뉴 5종의 이름, 조리 시간, 가격. 받침에 맞는 조사(을/를)도 붙여 줍니다. |
| `TableState.java` | 테이블 상태 흐름: 비어 있음 → 주문 대기 → 음식 대기 → 식사 중 → 빈 그릇. |
| `GameConfig.java` | 제한 시간, 인내심, 식사 시간 같은 **밸런스 숫자 모음**. |
| `DifficultyConfig.java` | 단계 시작 시각, 단계별 메뉴 수, 손님 간격, VIP 확률과 VIP 인내심, 가격 배수. |
| `UpgradeType.java` | 상점 강화 종류, 단계별 가격, 이동, 조리 배율(서버 판정과 화면 이동이 같은 값 사용). |
| `StoreInfo.java` | STATE 보조 정보(단계, VIP, 강화 단계)를 STORE_INFO 메시지로 바꾸고 되돌리는 코드. |
| `StoreLayout.java` | 식당 배치도(테이블·대기줄·부엌 좌표)와 "가까이 있는지" 판정. 서버의 판정과 클라이언트의 그리기가 같은 좌표를 씁니다. |
| `AppConfig.java` | `config.properties` → `config.local.properties` 순서로 설정을 읽습니다. |

**`server` · 서버**

| 파일 | 역할 |
|---|---|
| `ServerMain.java` | 서버 시작점. 서버 관리자 창을 띄웁니다. |
| `ServerFrame.java` | 서버 관리자 창. 포트 입력과 서버 시작, 로그 표시, 관리 명령(`status`, `help`, `quit`), 다른 노트북용 IP 1개 표시. |
| `ServerLogger.java` | 로그를 관리자 창과 `logs/server-날짜.log`에 함께 기록하고, 게임 결과를 `logs/results.csv`에 한 줄씩 추가합니다. |
| `GameServer.java` | 포트에서 접속을 기다리는 "문지기". 접속마다 전담 스레드를 붙이고, 1P는 바로 게임방, 2P는 대기실로 보냅니다. |
| `ClientHandler.java` | 접속자 한 명을 전담하는 스레드. 메시지를 읽어 대기실이나 게임방 대기줄에 전달하고, 메시지 보내기는 한 번에 하나씩만 하도록 잠급니다. |
| `VersusLobby.java` | 2P 대기실(최대 2명). 입장·준비·퇴장을 실시간으로 알리고, 둘 다 준비되면 게임방을 만듭니다. |
| `GameRoom.java` | 한 판을 진행하는 방. 카운트다운 → 0.1초마다 게임 시계(행동 처리 → 규칙 계산 → STORE_INFO, STATE 전송) → 종료와 승패 계산, 결과 기록. 이동 요청 거리 검증, 일시정지, 상대 끊김 처리도 담당합니다. |
| `game/Store.java` | **게임 규칙의 핵심**. 손님 도착, 인내심, 착석, 주문, 조리, 서빙, 식사, 청소, 골드, 만족도를 계산합니다. |
| `game/Customer.java` | 손님 한 명(메뉴, 생김새, 도착 시각, 남은 인내심 계산). |
| `game/Table.java` | 테이블 한 개(상태, 앉은 손님, 놓인 골드). |
| `game/Chef.java` | 플레이어 캐릭터의 서버 쪽 상태(위치, 들고 있는 음식, 조리 중인 메뉴). |
| `game/CustomerSchedule.java` | 손님 "예약 명단". 2P에서는 두 식당에 같은 씨앗값을 줘서 똑같은 손님이 오게 합니다. |

**`client` · 클라이언트**

| 파일 | 역할 |
|---|---|
| `ClientMain.java` | 클라이언트 시작점. |
| `NetworkClient.java` | 서버 접속, 보내기, 받기 전담. 받은 메시지는 `SwingUtilities.invokeLater`로 화면 스레드에 넘깁니다. |
| `ui/GameFrame.java` | 창 하나. 시작 → 대기실 → 게임 → 결과 화면을 `CardLayout`으로 넘기고, 서버 메시지를 알맞은 화면에 전달합니다. |
| `ui/TitlePanel.java` | 시작 화면(닉네임·IP·포트 입력, 모드 선택). |
| `ui/LobbyPanel.java` | 2P 대기실 화면(입장 표시, 준비 버튼). |
| `ui/GamePanel.java` | 게임 화면. 키보드 이동, 위치 전송, 상단 표시줄, 화면 반 나누기, 안내 문구, 카운트다운. |
| `ui/KitchenOverlay.java` | 부엌 화면. 큰 접시와 모서리 메뉴 카드, 마우스 끌어 놓기, 조리 진행 링, "요리 완료!" 표시. |
| `ui/ResultPanel.java` | 결과 화면(승패와 성적표). |
| `ui/ShopPanel.java` | 골드 상점 창. 보유 골드와 강화 단계에 따라 구매 버튼을 표시하고, 키보드 포커스를 게임 화면에 남깁니다. |
| `ui/UiKit.java` | 분식집 색상표, 한글 글꼴 고르기, 둥근 버튼, 입력창 꾸미기. |
| `render/StoreRenderer.java` | 스냅샷 하나로 식당 전체를 그립니다(내 식당·상대 식당 공통). 위아래 겹침 순서와 "SPACE 서빙하기" 같은 안내도 여기서 그립니다. |
| `render/Sprites.java` | 바닥, 벽, 메뉴판, 입구, 부엌, 테이블, 음식, 캐릭터, 손님, 인내심 바 등 **모든 그림**. 외부 이미지로 바꿀 때는 이 파일만 고치면 됩니다. |

---

## 7. 전체 구조와 흐름

### 7-1. 서버 중심 구조

```mermaid
flowchart TB
    subgraph Client["클라이언트 (각 노트북)"]
        UI["GamePanel<br/>키보드·마우스 입력<br/>화면 그리기 60fps"]
        NC["NetworkClient<br/>수신 스레드"]
        UI -- "MOVE · INTERACT · COOK<br/>(요청)" --> NC
        NC -- "invokeLater<br/>(화면 스레드로 전달)" --> UI
    end
    subgraph Server["서버 (A 노트북, 관리자 창)"]
        GS["GameServer<br/>접속 대기"]
        CH1["ClientHandler #1"]
        CH2["ClientHandler #2"]
        LB["VersusLobby<br/>대기실"]
        GR["GameRoom<br/>게임 루프 스레드 1개"]
        ST["Store × 2<br/>게임 규칙"]
        GS --> CH1 & CH2
        CH1 & CH2 -- "준비" --> LB
        LB -- 둘 다 준비 --> GR
        CH1 & CH2 -- "행동을 대기줄에 넣기" --> GR
        GR -- "0.1초마다 계산" --> ST
    end
    NC <-- "TCP 소켓<br/>한 줄 텍스트 메시지" --> CH1
    GR -- "STATE · TOAST · GAME_OVER" --> CH1 & CH2
```

이 프로젝트를 이해하는 데 필요한 원칙은 다섯 가지입니다.

1. **판단은 서버, 표시는 클라이언트.** 클라이언트는 "3번 테이블에 서빙하고 싶다"는 요청만 보냅니다. 서버가 규칙상 가능한지 확인한 뒤 결과를 상태(STATE)로 알려 줍니다. 그래서 두 화면의 점수가 서로 달라지지 않습니다.
2. **이동만 예외.** 키보드 이동은 반응 속도가 중요하므로 내 화면에서 바로 움직이고, 위치는 바뀌었을 때만 최대 0.1초에 한 번 서버에 알립니다(매 프레임 보내면 네트워크가 막힙니다).
3. **한 줄 처리.** 서버에서 게임 상태를 바꾸는 스레드는 게임방의 게임 루프 **하나뿐**입니다. 접속자 스레드들은 행동을 대기줄에 넣기만 하므로, 여러 스레드가 동시에 같은 데이터를 고쳐 생기는 버그를 피할 수 있습니다.
4. **매번 전체 상태 전송.** 사건(손님 등장 등)만 보내지 않고 0.1초마다 식당 상태 전체를 보냅니다. 메시지 하나가 어긋나도 다음 상태가 바로잡아 줍니다.
5. **화면은 화면 스레드에서만.** 네트워크 수신 스레드가 Swing 화면을 직접 고치면 가끔 깨지는 버그가 생기므로, 반드시 `invokeLater`로 넘깁니다.

### 7-2. 스레드 구성

| 위치 | 스레드 | 하는 일 |
|---|---|---|
| 서버 | `accept` | `ServerSocket.accept()`로 접속을 기다림 |
| 서버 | `client-N` (접속자마다 1개) | 그 사람의 메시지를 읽어 대기실·게임방에 전달, 6초 무응답 감지 |
| 서버 | `game-room` (게임방마다 1개) | 카운트다운, 0.1초 게임 시계, 상태 계산과 전송 |
| 서버 | `heartbeat` | 2초마다 모든 접속자에게 PING 전송 |
| 서버 | Swing 화면 스레드(EDT) | 관리자 창 로그 표시, 관리 명령 입력 |
| 클라이언트 | Swing 화면 스레드(EDT) | 입력 처리, 이동, 그리기 (`javax.swing.Timer` 16ms) |
| 클라이언트 | `game-receiver` | 서버 메시지를 받아 화면 스레드로 넘김 |
| 클라이언트 | `game-sender` | 접속과 메시지 전송(오래 걸릴 수 있어 화면이 멈추지 않게 따로) |
| 클라이언트 | `client-heartbeat` | 2초마다 서버에 PING 전송 |

### 7-3. 한 판의 흐름 (2P)

```mermaid
sequenceDiagram
    participant A as 클라이언트 A
    participant S as 서버
    participant B as 클라이언트 B
    A->>S: HELLO|주흔|VERSUS
    S-->>A: WELCOME, LOBBY
    B->>S: HELLO|차민|VERSUS
    S-->>A: LOBBY (2명)
    S-->>B: WELCOME, LOBBY (2명)
    A->>S: READY|true
    B->>S: READY|true
    S-->>A: START|0|2|주흔|차민
    S-->>B: START|1|2|주흔|차민
    S-->>A: COUNTDOWN 3 → 2 → 1 → 0
    S-->>B: COUNTDOWN 3 → 2 → 1 → 0
    loop 0.1초마다
        S-->>A: STORE_INFO, STATE(0번 식당), STORE_INFO, STATE(1번 식당)
        S-->>B: STORE_INFO, STATE(0번 식당), STORE_INFO, STATE(1번 식당)
    end
    A->>S: MOVE|230|210|true
    A->>S: INTERACT|230|210
    S-->>A: TOAST|1번 테이블 주문: 떡볶이
    A->>S: MOVE|550|140|false
    A->>S: COOK|TTEOKBOKKI
    S-->>A: COOK_DONE|TTEOKBOKKI
    A->>S: INTERACT|550|140 (완성 음식 픽업)
    Note over S: 제한 시간 종료
    S-->>A: GAME_OVER|0|2|주흔:84:21:742:25|차민:79:19:655:24
    S-->>B: GAME_OVER|...
    S-->>A: LOBBY (준비 해제된 대기실)
    S-->>B: LOBBY (준비 해제된 대기실)
```

### 7-4. 통신 규칙

메시지는 **한 줄 텍스트**이며 `종류|값1|값2|...` 모양입니다(UTF-8, 줄바꿈으로 구분). 사람이 읽을 수 있어 디버깅이 쉽습니다.

| 방향 | 종류 | 값 | 설명 |
|---|---|---|---|
| C→S | `HELLO` | 닉네임 \| `SOLO`/`VERSUS` | 접속 인사, 모드 선택 |
| C→S | `READY` | `true`/`false` | 대기실 준비 버튼 |
| C→S | `MOVE` | x \| y \| 왼쪽보기 | 내 캐릭터 위치 |
| C→S | `INTERACT` | x \| y | 위치에 따라 주문·서빙·픽업·그릇 회수·반납·음식 폐기 |
| C→S | `COOK` | 메뉴코드 | 해당 메뉴의 비어 있는 조리대 앞에서 조리 시작 |
| C→S | `DISCARD` | 손(0 왼손, 1 오른손) | 폐기 위치에서 양손 모두 음식일 때 고른 손의 음식 버리기 |
| C→S | `BUY` | 강화 종류(`MOVE_SPEED`/`COOK_SPEED`/`TABLE`) | 골드 상점 구매 요청. 골드, 최고 단계 확인은 서버 |
| C→S | `PAUSE` | `true`/`false` | 일시정지, 재개 요청(혼자 하기 영업 중에만 처리) |
| C→S | `LEAVE` | - | 정상 종료 |
| C→S | `CHAT` | 본문 | 공백 치환·앞뒤 공백 제거 후 1~200 UTF-16 단위 |
| S→C | `CHAT` | 접속번호 \| 닉네임 \| 본문 | 서버가 확인한 발신자 정보로 중계 |
| S→C | `WELCOME` | 접속번호 | 접속 확인 |
| S→C | `REJECT` | 이유 | 입장 거절(대기실 가득 참 등) |
| S→C | `LOBBY` | 번호:닉네임:준비 … | 대기실 현황 |
| S→C | `START` | 내슬롯 \| 인원 \| 닉네임0 \| 닉네임1 | 게임 화면으로 전환 |
| S→C | `COUNTDOWN` | 3, 2, 1, 0 | 0이면 시작 |
| S→C | `STATE` | (아래 참고) | 식당 하나의 전체 상태 |
| S→C | `OPEN_KITCHEN` | - | 부엌 화면 열기 |
| S→C | `COOK_DONE` | 메뉴코드 | 해당 조리대에 완성 음식이 남아 픽업 가능 |
| S→C | `TOAST` | 문구 | 화면에 잠깐 띄울 안내 |
| S→C | `GAME_OVER` | 승자 \| 인원 \| 닉네임:만족도:판매:골드:손님 … | 결과(승자 -1 무승부, -2 혼자 하기) |
| S→C | `STORE_INFO` | 슬롯 \| 단계 \| 테이블VIP \| 대기줄VIP \| 이동Lv \| 조리Lv \| 테이블Lv | 매 틱 STATE 바로 앞에 보내는 단계, VIP, 강화 단계 |
| S→C | `PAUSE` | `true`/`false` | 정지 상태 알림(혼자 하기 일시정지, 경쟁 중 상대 끊김) |
| 양방향 | `PING` | - | 2초마다 연결 확인. 6초 동안 아무 메시지도 없으면 끊긴 연결로 정리 |

**STATE 값 순서**

채팅 필드와 실행 방법은 [SPEC 4.3 채팅 규약과 실행 방법](SPEC.md#43-채팅-규약과-실행-방법)을 참고합니다.
게임 클라이언트는 기존 게임 소켓으로 CHAT을 주고받습니다. 서버는 2P 대기실 또는 진행 중인 같은 게임방의 참가자에게만 발신자를 포함해 중계합니다. 대기실·게임 화면은 같은 채팅 기록을 사용하며, 게임에서는 채팅창을 접거나 펼칠 수 있고 Enter로 다시 열 수 있습니다. 결과 화면과 1P에서는 채팅 입력을 제공하지 않습니다. 독립 검증용 채팅 서버·창도 별도로 남아 있습니다.

```text
STATE | 슬롯 | 남은시간ms | 골드 | 다녀간손님 | 판매수 | 만족도(-1=아직없음)
      | 캐릭터x | 캐릭터y | 왼쪽보기 | 왼손 | 오른손 | 조리대들
      | 테이블들  (상태:메뉴:인내심0~1000:골드:생김새 를 쉼표로)
      | 대기줄    (인내심:생김새 를 쉼표로, 비었으면 -)
```

예시:

```text
STATE|0|128000|214|7|6|84|300|296|true|TTEOKBOKKI|DISH|GIMBAP:1700,SUNDAE:0|WAITING_FOOD:TTEOKBOKKI:520:0:3,EATING:GIMBAP:-1:0:8,DIRTY:-:-1:41:0,WAITING_ORDER:-:820:0:13|900:5,250:16
```

테이블은 기본 4개이고 상점의 테이블 추가로 최대 6개까지 늘어나며, STATE에는 열린 테이블만 들어갑니다. 손은 메뉴코드, `DISH`(빈 그릇), `-`(빈손) 중 하나입니다. 조리대는 `메뉴코드:남은ms`를 쉼표로 연결합니다. 0은 픽업 대기, 목록에 없는 메뉴는 대기 상태이며 빈 목록은 `-`입니다. 서버는 이 형식으로 전송하므로 서버와 클라이언트를 함께 업데이트합니다.

**STORE_INFO 값 순서**

```text
STORE_INFO | 슬롯 | 단계(1~3) | 테이블별 VIP(0/1 쉼표) | 대기줄 VIP(0/1 쉼표, 비었으면 -) | 이동Lv | 조리Lv | 테이블Lv
```

예시: `STORE_INFO|0|3|1,0,0,0,1,0|0,0,0|1|1|2` (3단계, 1번과 5번 테이블 VIP, 테이블 6개)

단계, VIP, 강화 단계는 STATE 형식을 바꾸지 않도록 별도 메시지로 보냅니다. 서버는 매 틱 식당마다 STORE_INFO를 STATE 바로 앞에 보냅니다.

---

## 8. 밸런스 조절하기

숫자는 모두 `BunsikTycoon/src/bunsik/common/`의 `GameConfig.java`, `Menu.java`, `DifficultyConfig.java`(단계, VIP), `UpgradeType.java`(상점)에 모여 있습니다. 여기만 고치고 다시 빌드하면 됩니다(서버와 클라이언트 모두). 단계와 상점 값은 3-5, 3-6의 표를 참고합니다.

| 설정 | 현재 값 | 의미 |
|---|---|---|
| `GAME_DURATION_MS` | 180000 | 한 판 시간(3분) |
| `TABLE_COUNT` | 4 | 처음 테이블 수(바꾸면 `StoreLayout`의 좌표도 함께 수정) |
| `MAX_TABLE_COUNT` | 6 | 테이블 추가 강화 후 최대 테이블 수 |
| `QUEUE_CAPACITY` | 3 | 입구 대기줄 최대 인원 |
| `ARRIVAL_GAP_MIN_MS` | 4000 | 첫 손님 도착 시각. 이후 손님 간격은 `DifficultyConfig`의 단계별 값 사용 |
| `PATIENCE_MS` | 45000 | 손님 인내심(입장부터 서빙까지) |
| `EAT_MS` | 5000 | 식사 시간 |
| `TIP_RATE` | 0.5 | 팁 비율 |
| `PLAYER_SPEED` | 230 | 캐릭터 이동 속도 |

---

## 9. MVP 범위와 앞으로 할 일

### 9-1. MVP 목표 (실제 게임 서버 연동 검증 전)

- [ ] 서버 1개 + 클라이언트 2개 소켓 구조, 접속자별 스레드, 게임방 단일 루프
- [ ] 1P(혼자 하기)와 2P(경쟁 하기). 1P도 서버를 거쳐 같은 코드로 동작
- [ ] 2P 대기실: 실시간 입장 표시, 준비 버튼, 정원 2명, 3초 카운트다운
- [ ] 핵심 영업 흐름: 주문 → 조리(마우스 끌어 놓기) → 서빙 → 식사 → 치우기·골드
- [ ] 단일 인내심 바(입장~서빙), 표정 변화, 화난 손님 퇴장
- [ ] 상단 표시줄의 실제 서버 값 표시(골드·손님·판매·만족도·시간)
- [ ] 2P 화면 반 나누기, 상대 식당 실시간 표시, 숨기기(`H`)
- [ ] 공정한 경쟁(두 식당에 같은 손님 명단), 만족도 기준 승패와 결과 화면
- [x] 코드로 그린 분식집 임시 그래픽 (클라이언트 미리보기 검증)

### 9-2. 앞으로 할 일

- [x] **메뉴판 전용 일러스트 (주흔 jh)** — [세 버전 비교](docs/menu-illustration-preview.html) · [실제 게임 캡처](docs/menu-illustration-game.png)

- [x] **음식 픽셀아트 (주흔 jh)** — [게임 캡처](docs/food-design-game.png) 및 [다섯 메뉴의 용도별 비교](docs/food-design-preview.html) (다운로드 후 브라우저로 열기)

- [x] **식당·셰프·손님·음식 도트 통일 (주흔 jh)** — [플레이 화면과 이동 비교 및 실행 방법](docs/downtown-interior-preview/)

- [x] **1P 식당 도트 시안 (주흔 jh)** — [무료판 배경과 기존 화면 비교](docs/downtown-interior-preview/)

- [x] **게임 화면 문구 정리 (주흔 jh)**: 반복 주문 알림을 화면에서 숨기고 실제 닉네임의 식당 제목과 1P·2P 키 도움말을 정리. 상단 손 정보와 2P 상대 통계 문구를 제거하고 2P 식당 그림을 제목 바 바로 아래에 배치. Swing 화면 캡처와 자동 검증 완료.

- [x] **v2 게임 화면 배치 (주흔 jh)**: 동일 STATE·1200×700 `GamePanel` 렌더링을 v2와 비교해 테이블 위치, 셰프 크기, 조리 패널과 실제 상호작용 좌표를 조정. 비교 결과는 `docs/screenshots/v2-comparison.md`에 기록.

**2주차 담당 작업 (11/11~11/17)**
- [x] **A3 공통 게임 계약 (주흔 jh)**: 기존 README·SPEC 기준 합의 완료. 메뉴·상태·설정·좌표·STATE 왕복 변환 구현
- [x] **A4 게임 화면 (주흔 jh)**: 스크린샷 기반 임시 상태 표시, 이동·경계·안내, 비동기 네트워크. 렌더링·루프백 소켓 검증 완료. 접속/상태 대기 분리와 실패·재시도 검사 보완 (실제 GUI·게임 서버 연동은 별도 검증)
- [ ] **A5 1P 흐름 (주흔 jh)**: 키보드 메뉴 선택·조리·서빙·폐기·결과·다시 하기. 메뉴별 독립 조리, 픽업, 양손 운반과 설거지통 구현. 실제 1P 플레이 확인 대기
- [x] **A6 2P 경쟁 화면 (주흔 jh)**: 준비·취소, 시작 입력 잠금, 슬롯별 화면, 상대 식당 표시 전환, 서버 결과와 같은 연결로 대기실 복귀. 두 노트북과 실제 키보드 검증은 아래 실전 테스트에서 확인

**1차 기반 구축**
- [x] **채팅 기반 (주흔 jh)**: CHAT 규약·독립 서버·클라이언트 구현, 두 소켓 자동 검증 완료. 게임 화면 연동과 두 노트북 테스트는 후속 작업
- [x] **공통 메시지·설정 (주흔 jh)**: `MessageType`, `Message`, `AppConfig`, 설정 파일 구현 및 Java 21 대상 컴파일·자동 검증 완료. 서버 연동과 두 클라이언트 통신 검증은 서버 기반 작업 후 진행

**제안서 기능 중 아직 안 한 것**
- [ ] **2P H키 실전 확인**: 키를 길게 눌렀을 때 한 번만 전환되는지, 상대 식당 버튼 사용 후 이동·SPACE가 동작하는지 실제 키보드로 확인
- [x] **게임 중 채팅 (주흔 jh)**: 기존 `CHAT` 규약으로 대기실·2P 게임방 채팅 중계, `Enter` 입력·전송 후 게임 조작 포커스 복귀와 채팅창 접기 구현. 자동 검사와 화면 확인 완료. 두 노트북 모두 새 클라이언트로 하는 교차 검증은 병합 후 진행
- [x] **이모티콘 채팅 (주흔 jh)**: `:smile:`(웃는 얼굴), `:cry:`, `:heart:`, `:broken_heart:`, `:fire:`, `:trophy:` 순서로 기존 CHAT 본문에 담아 대기실·게임 채팅에 이미지로 표시. 허용되지 않은 코드는 전송 거절, 누락된 이미지는 코드 텍스트로 표시. 자동 검증 완료, 두 노트북 화면 확인 대기
- [x] **정식 연결 끊김 처리 (차민 cm)**: 영업 중 상대 끊김은 정지와 안내 후 남은 사람 승리, 카운트다운 중 끊김은 경기 취소와 대기실 복귀, 1P 일시정지(`P`), 서버 종료 안내, 2초 PING과 6초 무응답 감지
- [x] **서버 로그 정식화 (차민 cm)**: 시간 표시, 파일 저장, 게임 결과 기록, 관리자 명령(`status`, `help`, `quit`). 자동 검증 통과, 두 노트북 운영 검증은 별도 진행
- [x] **단계별 난이도 (차민 cm)**: 0, 60, 120초에 단계 상승, 단계별 메뉴 수와 손님 간격을 `DifficultyConfig`로 관리, 2P 두 식당 같은 기준
- [x] **VIP 손님 (차민 cm)**: 인내심 60%, 가격 2배. 서버는 STORE_INFO로 전송, 화면의 VIP 표시는 후속 작업
- [x] **골드 상점·아이템 (차민 cm)**: 이동 속도, 요리 속도, 테이블 추가(최대 6개). `B`키 상점 창, 구매 검증과 골드 차감은 서버

**그래픽·편의**
- [x] **조리대별 픽업 판정 범위 (주흔 jh)**: 각 메뉴 조리대의 발바닥 판정 영역과 폐기·싱크대 위치를 조정하고, 다섯 메뉴 가장자리 픽업과 화면 안쪽 싱크대 상호작용을 자동 검증
- [x] **#44 픽셀 식당 그림과 메뉴판 확대 (주흔 jh)**: v2 시안을 열어 대조한 뒤 개별 요리사·테이블·의자·표정별 손님 이미지를 제작하고 메뉴판·조리대 음식 그림을 확대. 1P·2P Swing 실행 화면 캡처와 리소스 누락 대체 그림 검증 완료. 시안과 실행 화면 비교는 [이 이미지](docs/screenshots/issue-44-reference-vs-running.png)에 기록
- [x] **게임 화면 도움말·나가기 확인 (#43, 주흔 jh)**: 화면 안내를 간소화하고 시작·대기실·게임 도움말과 ESC 확인창을 추가. 1P 확인 중에는 서버 PAUSE를 요청하고 2P 영업 시간은 계속 진행하도록 구현. Java 21 자동 검증 완료, 두 노트북 수동 확인 대기
- [x] **픽셀 음식·폰트 적용 (주흔 jh)**: `docs/food-layout-preview/`를 시각 기준으로 독립 음식 PNG 5종을 새로 생성하고 메뉴판·조리대·말풍선·테이블·손·시작 화면에 연결. DOS명조와 음식 PNG를 실행 리소스·JAR에서 로드하고 단일 PC 화면을 확인함. PNG는 이번 작업에서 생성한 시안이며 별도 최종 승인본으로 표시하지 않음
- [x] **A9 게임 그래픽 리소스 (주흔 jh)**: 기존 식당 그림을 유지하며 직접 제작한 손님 다리 2프레임과 화면 전용 입구→대기줄→테이블 이동 애니메이션 적용. 클래스패스·JAR·누락 리소스 검증 완료
- [x] **음식 배치 시안 (주흔 jh)**: v2 식당 화면의 음식·조리 상태 아이콘을 유지하고 싱크대·쓰레기통 배치만 수정한 미리보기와 필요 리소스를 `docs/food-layout-preview/`에 보관. 실제 게임 UI 적용은 후속 작업
- [ ] **나머지 그림의 이미지 교체**: 음식·요리사·테이블·손님은 개별 PNG로 교체했음. 식당 배경 등 남은 Java2D 그림의 이미지화는 별도 범위. 이미지 출처와 라이선스는 아래 표에 기록
- [x] 손님 걷기 애니메이션(STATE의 대기줄·테이블 변화에 따라 화면에서만 보간, 서버 로직 유지)
- [ ] 1P 결과 화면에 "다시 하기" 버튼
- [ ] 효과음, 배경음(선택)

**품질·제출 준비**
- [ ] 두 노트북 실전 테스트 체크리스트: 동시 행동, 게임 중 창 닫기, 서버 먼저 끄기, 연속 재시작, 학교 와이파이와 핫스팟
- [x] 서버의 위치 검증 강화: 마지막 위치에서 이동 속도로 갈 수 없는 MOVE, INTERACT는 무시하고 로그 기록 (차민 cm)
- [x] **서버 실행창 디자인 (차민 cm)**: 게임 화면과 같은 색상, 글꼴, 버튼. 다른 노트북용 IP 1개만 표시
- [x] **A10 실행 패키징 (주흔 jh)**: Java 21 대상 JAR과 Windows 실행 스크립트·README 안내. JAR의 리소스와 단일 PC GUI 1P·2P 전환·채팅·경기 재시작 검증 완료. 두 노트북 연결과 수동 전체 플레이는 아래 절차로 추가 검증
- [ ] 팀원별 시연 영상 준비(동영상 발표는 각자)

### 9-3. 두 노트북 실기기 검증 절차 (율리·차민)

1. 두 노트북에 Java 21 이상을 준비하고 같은 빌드의 `out\bunsik-tycoon.jar`를 사용합니다. A에서 서버를 켜고 포트 `9999`의 **서버 시작**을 누릅니다. B에서는 A 서버 창에 표시된 LAN IPv4와 포트로 접속합니다. 두 기기가 같은 네트워크에 있는지 확인합니다.
2. A와 B에서 `run-client.cmd`를 실행하고 서로 다른 닉네임으로 **경쟁 하기 (2P)**를 누릅니다. 양쪽 대기실의 이름·준비 표시, 준비 취소, 두 명 준비 후 카운트다운을 확인합니다.
3. 경기에서 각자 이동·`SPACE` 주문/조리/집기/서빙/그릇 치우기를 해 봅니다. 두 화면의 내 식당·상대 식당 값과 손님 입구→대기줄→테이블 걷기 그림을 비교합니다. `H` 길게 누르기와 상대 식당 버튼을 각각 시험합니다.
4. 대기실과 경기에서 한글 채팅, `:smile:` 등 이모티콘 버튼을 양쪽에서 보내고 양쪽에 그림이 보이는지 확인합니다. 채팅 입력 후 이동·`SPACE` 포커스가 돌아오는지도 확인합니다.
5. 한 판을 끝까지 진행해 결과 수치·승패를 확인하고 **대기실로** 돌아가 재준비 후 두 번째 경기를 시작합니다. 1P에서도 한 판을 끝까지 진행해 결과와 **다시 하기**를 확인합니다.
6. 경기 중 한쪽 창 닫기, 서버 먼저 종료, 연속 재시작을 시험하고 안내와 복귀 상태를 기록합니다. 학교 와이파이에서 연결이 막히면 핫스팟에서도 시험합니다. 각 단계의 OS, Java 버전, IP/포트, 결과와 재현 단계를 기록해 담당자에게 전달합니다.

이 절차는 실기기 확인용이며, 현재 저장소의 단일 PC 검증 결과를 두 노트북 검증으로 간주하지 않습니다.

---

## 10. 팀과 사용한 자료

| 이름 | 담당 |
|---|---|
| 이주흔 | 공통 메시지·설정, 클라이언트 화면·조작, 게임 중 채팅·이모티콘, A9 그래픽 리소스, A10 패키징·문서 |
| 문차민 | 게임 서버·방·영업 규칙, 난이도·상점 연동, 서버 로그·관리 명령과 이동 검증 |

- **자료 구분**: 식당의 일부 Java2D 그림과 채팅 이모티콘은 저장소 코드에서 직접 그렸습니다. 음식 PNG 5개는 이미지 생성 도구로 독립 제작했습니다. #44 요리사·테이블·의자·손님 PNG는 v2 화면을 참고해 이 프로젝트에서 개별 픽셀 그림으로 새로 제작했습니다. 게임 로직과 서버·클라이언트 네트워크 코드는 직접 작성했습니다.
- 외부 이미지를 추가하면 이 표에 출처를 기록합니다.

| 자료 | 출처 | 사용 위치 |
|---|---|---|
| 효과음 11종 | [512 Sound Effects (8-bit style)](https://opengameart.org/content/512-sound-effects-8-bit-style), Juhani Junkala, CC0 | `BunsikTycoon/resources/sounds/` 골드 획득, 주문 받기, 서빙, 화난 손님, 단계 상승, 카운트다운, 1P 게임 완료, 2P 승리, 2P 패배, 버튼, 상점 구매 |
| 음식 폐기 효과음 | [100 CC0 metal and wood SFX](https://opengameart.org/node/85875), CC0. OGG를 모노 PCM WAV로 변환 | `BunsikTycoon/resources/sounds/penalty.wav` |
| 배경 음악 3곡 | [Chiptune Adventures](https://opengameart.org/content/4-chiptunes-adventure), Juhani Junkala, CC0. 모노 22kHz WAV로 변환 | 경쟁 대기실 `bgm-lobby.wav`, 게임 1단계 `bgm-stage1.wav`, 게임 2단계 이상 `bgm-stage2.wav` |
| 배경 음악 | [Overworld Theme](https://opengameart.org/content/overworld-theme-0), CC0. 모노 22kHz WAV로 변환 | 시작 화면 `bgm-title.wav` |
| 배경 음악 | [Flowerbed Fields (Loop)](https://opengameart.org/content/flowerbed-fields-loop), CC0. 모노 22kHz WAV로 변환 | 결과 화면 `bgm-result.wav` |
| 메뉴판 전용 일러스트 5종 | 기존 분식왕 음식과 시안을 참고해 OpenAI 이미지 생성 도구로 새로 제작한 투명 PNG | `BunsikTycoon/resources/food/illustration/` · 기본 메뉴판에서만 사용. 이전 도트 메뉴판은 대체 그림으로 보존 |
| 음식 도트 25장 | 프로젝트 직접 제작. 외부 팩 미사용. [무료판 검토 기록](docs/food-design-preview.html) | 기본 게임의 `BunsikTycoon/resources/food/{station,menu,icon,hand,serving}/`. 기존 5장은 이전 디자인 및 누락 시 대체용 |
| 기본 식당 도트 | 프로젝트 직접 제작, 기존 음식 5종을 실행 중 축소해 재사용 | [캐릭터·가구·음식 변경 내역](docs/downtown-interior-preview/) |
| Downtown Eats & Nights FREE v1.0 | [dotplays · itch.io](https://dotplays.itch.io/downtown-eats-and-nights-16x16-top-down-interior-tileset) · 게임 내 수정 및 상업 이용 허용, 에셋 자체 재배포 금지 | [1P 식당 시안](docs/downtown-interior-preview/) 전용 로컬 ZIP |
| DOSMyungjo.ttf | [Damheo Lee의 hurss/fonts](https://github.com/hurss/fonts), MIT 라이선스·저작자 고지 포함 | `docs/food-layout-preview/fonts/` 원본, `BunsikTycoon/resources/fonts/` 실행 리소스 |
| 음식 PNG 5종 | OpenAI 이미지 생성 도구로 이 프로젝트를 위해 개별 생성. `docs/food-layout-preview/preview.png`는 스타일 참고만 하고 잘라 쓰지 않음 | `BunsikTycoon/resources/food/`의 떡볶이·김밥·순대·튀김·어묵 |
| 요리사·테이블·의자·표정별 손님·손님 다리 PNG | `food-pixel-dosmyungjo-kitchen-v2.png`의 색·시점·픽셀 윤곽을 참고하여 프로젝트 작업 중 Java2D 픽셀 도형으로 개별 제작. 합성 시안을 자르지 않음 | `BunsikTycoon/resources/sprites/`의 `chef-pixel.png`, `table-pixel.png`, `chair-pixel.png`, `customer-*.png` |
| 싱크대·쓰레기통 PNG | 프로젝트 작업 중 생성된 `docs/food-layout-preview/food-layout-assets/`의 개별 PNG를 실행 리소스로 복사 | `BunsikTycoon/resources/sprites/sink-pixel-wide.png`, `trash-pixel.png` |

<sub>본 저장소는 한성대학교 네트워크 프로그래밍 수업 텀프로젝트용입니다.</sub>
