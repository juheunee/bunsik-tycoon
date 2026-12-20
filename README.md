<div align="center">

# 🍢 도전! 분식왕

**손님 주문 받고 · 요리하고 · 서빙하고 · 치우고!**<br>
Java 소켓으로 만든 1인/2인 실시간 분식집 운영 게임

![Java](https://img.shields.io/badge/Java-21+-D83A2B?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-F08A24)
![Socket](https://img.shields.io/badge/Network-TCP%20Socket-4C9A2A)
![Status](https://img.shields.io/badge/status-Final-FFC93C)
[![CI](https://github.com/juheunee/bunsik-tycoon/actions/workflows/ci.yml/badge.svg)](https://github.com/juheunee/bunsik-tycoon/actions/workflows/ci.yml)

<img src="docs/screenshots/final/solo.png" width="900" alt="혼자 하기에서 첫 주문을 기다리는 식당과 다섯 메뉴">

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
| **경쟁 하기 (2P)** | 각자 식당을 운영하며 상대 식당도 실시간으로 봅니다. 두 가게의 손님 도착 일정과 희망 메뉴는 같지만, 대기줄이 꽉 차면 손님을 놓칠 수 있습니다. |

**주요 기능**

- 🧑‍🍳 **서버가 판정하는 실시간 영업**: 손님 도착, 인내심, 조리 시간, 골드, 승패를 서버가 0.1초마다 계산하고 클라이언트는 행동 요청과 화면 표시만 맡습니다.
- 🍱 **양손 운반과 다섯 조리대**: 메뉴마다 조리대를 따로 쓰고, 두 손으로 음식과 빈 그릇을 나릅니다.
- 👑 **손님 유형과 단계**: VIP 손님, 느긋한 손님, 1분마다 오르는 난이도, 연속 서빙 콤보와 음식 폐기 벌점이 있습니다.
- 🛒 **골드 상점**: 이동 속도, 요리 속도, 테이블 추가를 `B` 키 창에서 강화합니다.
- 💬 **2P 채팅과 이모티콘**: 대기실과 경기 중에 같은 연결로 대화합니다.
- 🏆 **기록과 소리**: 닉네임별 영업 기록, 효과음 12종과 화면별 배경 음악, 음량 설정을 제공합니다.
- 🖥️ **서버 관리자 창**: 다른 노트북이 접속할 IP 표시, 로그 파일과 결과 기록, `status`, `help`, `quit` 명령을 제공합니다.

**2P 승리 기준**은 손님 만족도입니다. 높은 쪽이 이깁니다. 만족도가 같으면 판매한 메뉴 수가 많은 쪽, 그것도 같으면 무승부입니다.

네트워크 프로그래밍 수업에서 배운 TCP 소켓과 스레드로 한 판을 함께 진행하는 것이 목표였습니다. 1P도 서버에 접속합니다. 클라이언트가 이동과 행동을 요청하면 서버가 각 식당의 손님, 조리 시간, 골드와 승패를 계산해 참가자에게 보냅니다. 같은 주문이라도 얼마나 빨리 서빙했는지에 따라 만족도와 팁이 달라집니다.

---

## 2. 스크린샷

**실제 접속 화면** · 최종 버전을 한 PC에서 실행해 서버와 클라이언트를 연결한 화면입니다. 맨 위는 1P입니다. 메뉴판에는 다섯 음식의 일러스트가, 오른쪽 조리대에는 큰 용기에 담긴 도트 그림이 보입니다.

| 시작 화면 | 2P 대기실 |
|---|---|
| ![닉네임과 서버 입력](docs/screenshots/final/title.png) | ![두 명 입장](docs/screenshots/final/lobby.png) |
| **카운트다운** | **1P 일시정지** |
| ![시작 3초 전](docs/screenshots/final/countdown.png) | ![P로 정지](docs/screenshots/final/pause.png) |
| **2P 경쟁** | **채팅과 이모티콘** |
| ![두 식당](docs/screenshots/final/versus.png) | ![채팅창과 이모티콘](docs/screenshots/final/chat.png) |

<details>
<summary>골드 상점, 도움말, 나가기 확인창, 영업 기록, 소리 설정 보기</summary>

| 골드 상점 (`B`, 숫자 키 강화) | 도움말 | ESC 확인창 |
|---|---|---|
| ![강화 목록과 숫자 키](docs/screenshots/final/shop.png) | ![조작 도움말](docs/screenshots/final/showHelp.png) | ![게임 나가기](docs/screenshots/final/confirmExit.png) |
| **영업 기록 (예시 기록)** | **소리 설정** | |
| ![닉네임별 최고 기록과 최근 영업](docs/screenshots/final/records.png) | ![배경 음악과 효과음 음량](docs/screenshots/final/sound.png) | |

</details>

**Swing 미리보기** · 같은 JAR에 테스트용 식당 상태를 넣어 그렸습니다. 아래는 주문 말풍선과 서빙 후 식사 중인 손님, 양손에 든 음식과 빈 그릇, 조리 완료와 진행 표시를 한 화면에서 볼 수 있는 예입니다.

![떡볶이 픽업 후 운반과 조리대 상태](docs/screenshots/final/kitchen.png)

| 같은 음식을 양손에 들고 서빙할 손 선택 | 영업 종료와 성적표 예시 |
|---|---|
| ![왼손과 오른손 선택](docs/screenshots/final/hands.png) | ![1P 결과](docs/screenshots/final/result.png) |

---

## 3. 게임 방법

### 3-1. 영업 흐름

3초 카운트다운 후 180초 동안 영업합니다. 손님 한 명을 기준으로 보면 다음과 같습니다.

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
3. **서빙**은 주문한 테이블 옆에서 `SPACE`를 누릅니다. 주문과 일치하는 음식이 한 손에만 있으면 그 손으로 바로 줍니다. 맞는 음식이 없으면 서빙되지 않고 음식과 점수도 그대로입니다.
4. **치우기**는 식사 후 빈손이 있을 때 `SPACE`를 누릅니다. 그릇을 집는 순간 골드를 받고 테이블이 빕니다. 싱크대에서 `SPACE`를 누르면 양손의 그릇만 한꺼번에 내려놓습니다. 남은 음식은 쓰레기통에서 버릴 수 있습니다.
5. **마감** 때 서버가 만족도와 판매 수로 결과를 정합니다. 서빙한 음식은 판매 수에 들어가지만 미처 치우지 못한 테이블의 골드는 받지 못합니다.

### 3-2. 조작법

| 모드 | 입력 | 동작 |
|---|---|---|
| 공통 | 방향키 또는 `W A S D` | 상하좌우 이동. 조리대 칸 안으로는 들어갈 수 없고, 조리대 왼쪽 벽에 붙어 발 높이를 메뉴에 맞춥니다. 싱크대·쓰레기통은 칸 안으로 들어가 발밑을 맞춥니다. |
| 공통 | 테이블에서 `SPACE` | 주문 받기 → 서빙 → 식사 후 빈 그릇 회수 |
| 공통 | 메뉴별 조리대에서 `SPACE` | 대기 중이면 조리 시작, 완료 상태면 빈손으로 픽업. 조리 중에는 다시 시작할 수 없습니다. |
| 공통 | 싱크대 / 쓰레기통에서 `SPACE` | 설거지 / 음식 폐기. 음식이 하나면 바로 버립니다. |
| 공통 | 손 선택 중 `←` 또는 `A` / `→` 또는 `D` | 왼손 / 오른손으로 즉시 확정합니다. 선택 중에는 이동이 멈추며 `SPACE`로 취소합니다. |
| 공통 | `B` | 골드 상점 열기·닫기. 영업은 계속되며 상점을 연 채로 이동할 수 있습니다. |
| 공통 | 상점이 열린 동안 `1` `2` `3` | 이동 속도, 요리 속도, 테이블 추가를 삽니다. 구매 버튼을 마우스로 눌러도 됩니다. |
| 공통 | `?` 버튼 | 도움말을 열고 닫기 버튼이나 `Esc`로 닫습니다. |
| 공통 | 스피커 버튼 | 배경 음악과 효과음 음량, 음소거를 바꿉니다. 시작 화면, 대기실, 게임 화면에 있습니다. |
| 공통 | 트로피 버튼 | 닉네임별 1P, 2P 영업 기록(최고 기록과 최근 10판)을 봅니다. 시작 화면과 대기실에 있습니다. |
| 공통 | 게임에서 `Esc` | 나가기 확인창에서 ‘나가기’를 누르면 종료합니다. ‘계속하기’, `Esc` 또는 `Enter`로 취소합니다. 1P는 확인창이 떠 있는 동안 소리도 꺼집니다. |
| 1P | `P` | 서버에 일시정지·재개를 요청합니다. 나가기 확인창은 1P 영업을 자동으로 멈춥니다. 도움말은 입력만 막으므로 시간을 멈추려면 먼저 `P`를 누르세요. |
| 2P | `H` 또는 상대 식당 버튼 | 상대 화면 숨기기·보이기 |
| 2P | `Enter` | 게임 중 채팅 입력을 열고 다시 누르면 전송 후 게임 조작으로 돌아갑니다. 대기실에서는 입력란에 바로 씁니다. |
| 2P | 채팅 중 `Esc` / 얼굴 버튼 | 작성 취소 / 이모티콘을 넣은 뒤 `Enter`로 전송 |

**손을 직접 고를 때**는 두 가지입니다. 주문한 떡볶이를 양손에 하나씩 들고 테이블에서 `SPACE`를 누르면 어느 쪽을 줄지 고릅니다. 쓰레기통에서는 양손이 모두 음식이면 메뉴가 달라도 고릅니다. 음식과 빈 그릇을 들고 있다면 음식만 바로 버립니다.

### 3-3. 손님과 인내심

- 손님은 등장할 때 이미 먹고 싶은 메뉴가 정해집니다. 입구에서 먼저 온 순서로 빈자리에 앉고, 주문을 받아야 메뉴가 보입니다. 대기줄이 3명이면 새 손님은 들어오지 않고 감점도 없습니다.
- 인내심은 입구에 도착할 때부터 줄어듭니다. 착석하거나 주문을 받아도 초기화되지 않습니다. 음식이 나오기 전에 0이 되면 화를 내며 떠나고 0점으로 집계됩니다.
- **만족도**는 서빙 순간의 남은 인내심 비율을 100점으로 환산해 합한 뒤, 서빙 수와 화나서 떠난 수의 합으로 나눠 반올림합니다. 아직 평가가 없으면 서버 값은 `-1`이고 승부를 가릴 때는 0으로 봅니다.

### 3-4. 메뉴와 점수

| 메뉴판 | 메뉴 | 기본 가격 | 조리 시간 |
|---|---|---:|---:|
| <img src="BunsikTycoon/resources/food/illustration/tteokbokki.png" width="76" alt="떡볶이"> | 떡볶이 | 30G | 4초 |
| <img src="BunsikTycoon/resources/food/illustration/gimbap.png" width="76" alt="김밥"> | 김밥 | 25G | 3초 |
| <img src="BunsikTycoon/resources/food/illustration/sundae.png" width="76" alt="순대"> | 순대 | 35G | 5초 |
| <img src="BunsikTycoon/resources/food/illustration/twigim.png" width="76" alt="튀김"> | 튀김 | 40G | 6초 |
| <img src="BunsikTycoon/resources/food/illustration/eomuk.png" width="76" alt="어묵"> | 어묵 | 20G | 3초 |

- 조리대는 각각 **대기 → 조리 중 → 완료 → 픽업 후 대기** 순으로 바뀝니다. 빈손이 없어도 조리를 시작할 수 있습니다. 주문 전에 미리 만들 수 있고, 완성품을 집기 전까지 같은 조리대에는 한 접시만 놓입니다.
- **회수 골드 = 판매 가격 + 팁**입니다. 팁은 `판매 가격 × 0.5 × 서빙 때 남은 인내심 비율 × 손님별 팁 배율 × (1 + 콤보 보너스)`를 반올림합니다. 예를 들어 일반 손님에게 인내심 60%일 때 첫 떡볶이를 주면 30G에 팁 9G를 더해 39G입니다.
- 20초 이내에 이어서 서빙하면 두 번째부터 팁에 10%씩 최대 50%를 더합니다. 20초를 초과하거나 손님이 화나서 떠나면 콤보가 끊깁니다. 폐기하면 기본 가격의 30%를 반올림해 보유 골드 한도에서 뺍니다.

### 3-5. 단계와 VIP 손님

첫 손님은 4초 후에 옵니다. 이후에는 도착 예정 시각의 단계로 주문 후보와 다음 간격을 정합니다. 두 식당은 같은 난수 초깃값을 사용합니다.

| 단계 | 영업 경과 | 주문 후보 | 다음 손님까지 | VIP |
|---|---|---|---|---|
| 1 | 0~59초 | 떡볶이·김밥·순대 | 6~9초 | 0% |
| 2 | 60~119초 | 튀김 추가 | 4~7초 | 15% |
| 3 | 120~179초 | 어묵 추가 | 3~5초 | 25% |

일반 손님은 45초, 왕관을 쓴 VIP는 27초(60%)를 기다립니다. VIP는 판매 가격이 2배라 팁의 기준 금액도 커집니다. 찻잔 표시가 있는 느긋한 손님은 매 단계 10% 확률로 등장하며 67.5초를 기다리고 팁은 절반입니다. 단계가 올라가도 테이블은 자동으로 늘지 않습니다.

### 3-6. 골드 상점

| 강화 | 1단계 | 2단계 | 3단계 | 효과 |
|---|---:|---:|---:|---|
| 이동 속도 | 40G | 80G | 120G | 기본 속도의 115%, 130%, 145% |
| 요리 속도 | 50G | 100G | 150G | 다음 조리부터 기본 시간의 85%, 70%, 55% |
| 테이블 추가 | 80G | 160G | — | 4개 → 5개 → 6개 |

서버가 현재 단계의 다음 가격을 확인하고 구매에 성공할 때만 골드를 뺍니다. 잔액이 부족하거나 최대 단계에 도달했거나 추가할 테이블 자리가 없으면 구매할 수 없습니다.

---

## 4. 빠른 시작

### 4-1. 준비물

- **JDK 21 이상**. Windows PowerShell에서 `java -version`, `javac -version`, `jar --version`을 확인합니다. `build-jar.cmd`는 `JAVA_HOME`이 있으면 그 JDK의 `javac.exe`와 `jar.exe`를 사용하고, 없으면 PATH를 사용합니다. 실행 스크립트도 같은 순서를 따릅니다. 검증 스크립트는 PATH의 `java`와 `javac`를 사용합니다.
- JAR을 만드는 PC에는 JDK가 필요합니다. 만들어진 JAR만 실행하는 PC에는 Java 21 이상 런타임이 필요합니다. 외부 라이브러리와 빌드 도구는 필요 없습니다.
- 기본 포트는 TCP `9999`입니다. `config.properties`와 개인용 `config.local.properties`는 **실행한 폴더**에서 읽으며, 파일이 없어도 기본값(`127.0.0.1:9999`)으로 실행됩니다. PNG는 JAR 내부 클래스패스에서 읽습니다.

### 4-2. 내려받기와 빌드

```powershell
git clone https://github.com/juheunee/bunsik-tycoon.git
cd bunsik-tycoon
```

Windows PowerShell에서 저장소 루트로 이동한 뒤 실행합니다. 필요하면 `JAVA_HOME`을 설치한 JDK 폴더(`bin`의 상위 폴더)로 지정합니다.

```powershell
.\build-jar.cmd
```

결과물은 `out\bunsik-tycoon.jar`입니다. `run-server.cmd`와 `run-client.cmd`는 스크립트 위치에서 JAR을 찾으므로 다른 폴더에서 실행해도 됩니다. 설정 파일은 현재 작업 폴더에서 읽습니다. macOS 또는 Linux에서 개발 빌드할 때는 다음을 사용합니다.

```bash
mkdir -p out
find BunsikTycoon/src -name '*.java' > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
cp -R BunsikTycoon/resources/. out/
```

Windows PowerShell 창을 세 개 열고 각 창에서 저장소 루트로 이동해 아래 명령을 하나씩 실행합니다. PATH의 Java가 21 미만이면 각 창에서 위의 `JAVA_HOME`을 설정합니다.

```powershell
.\run-server.cmd   # 창 1: 서버 관리 창에서 포트 9999 확인 후 '서버 시작' 클릭
.\run-client.cmd   # 창 2: 첫 번째 클라이언트
.\run-client.cmd   # 창 3: 두 번째 클라이언트(2P 시험용)
```

직접 실행할 때는 다음 두 명령을 각각 사용합니다.

```powershell
java -cp out\bunsik-tycoon.jar bunsik.server.ServerMain
java -jar out\bunsik-tycoon.jar
```

서버와 클라이언트의 진입점은 각각 `bunsik.server.ServerMain`, `bunsik.client.ClientMain`입니다. JAR에는 `emoticons/*.png`, `sprites/*.png`, `food/` 아래의 용도별 PNG, `fonts/DOSMyungjo.ttf`, `sounds/*.wav`가 포함됩니다. 서버 관리 창의 **서버 시작**을 누르기 전에는 접속되지 않습니다.

**자동 검사**도 저장소 루트에서 실행합니다. 두 번째 명령은 첫 번째 검사를 포함합니다.

```powershell
.\verify-foundation.cmd
.\verify-game.cmd
```

### 4-3. 혼자 하기 (노트북 1대)

1. `run-server.cmd`를 실행해 서버 창에서 **서버 시작**을 누릅니다.
2. `run-client.cmd`를 실행하고, 닉네임을 입력합니다. 입력창은 앞뒤 공백을 뺀 1~20자까지 받지만 서버에는 10자까지만 남습니다. `|`, 콜론, 쉼표, 줄바꿈은 피하세요. 서버 IP를 `127.0.0.1`, 포트를 `9999`로 맞춘 뒤 **혼자 하기 (1P)**를 누릅니다. 3초 카운트다운이 끝나면 이동과 `SPACE` 상호작용을 할 수 있습니다.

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
3. **B 노트북**에서 클라이언트를 실행하고, 서버 IP에 1번에서 본 A의 IP를 입력하고 포트도 서버와 맞춘 뒤 **경쟁 하기**를 누릅니다.
4. 대기실에서 두 사람 모두 **준비**를 누르면 3초 카운트다운 후 시작합니다.
5. 결과 화면에서 **대기실로**를 누르면 접속을 유지한 채 돌아갑니다. 두 사람이 다시 준비하면 다음 경기가 시작됩니다.

> 노트북 1대로 시험할 때는 위처럼 클라이언트를 두 개 띄우고 둘 다 `127.0.0.1:9999`로 접속하면 됩니다. 두 노트북 검증은 별도 실제 기기 시험이 필요합니다.

### 4-5. IDE에서 실행하기

**IntelliJ IDEA**
1. `File > Open`으로 저장소 폴더를 엽니다.
2. `File > Project Structure > Project`에서 SDK를 21 이상으로 맞추고, `Modules`에서 `BunsikTycoon/src` 폴더를 **Sources**, `BunsikTycoon/resources`를 **Resources**로 지정합니다.
3. `bunsik.server.ServerMain`과 `bunsik.client.ClientMain`을 각각 실행합니다.
4. 실행 설정(Run Configuration)의 **Working directory를 저장소 최상위 폴더**로 설정하면 공유 설정 파일을 읽습니다. 다른 폴더에서도 기본값으로 실행되며, 해당 폴더의 설정 파일이 있으면 그 값을 읽습니다. 클라이언트를 두 개 띄우려면 `Modify options > Allow multiple instances`를 켭니다.

**Eclipse**
1. `File > New > Java Project`에서 `Use default location`을 끄고 저장소 폴더를 고릅니다(JDK 21 이상).
2. `BunsikTycoon/src`와 `BunsikTycoon/resources`가 모두 소스 폴더로 잡혔는지 확인합니다. 빠졌다면 `Build Path > Use as Source Folder`로 `resources`를 추가하세요.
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

프로그램은 실행한 폴더에서 아래 순서로 읽고, 뒤의 값이 앞의 값을 덮어씁니다.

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

서버 창은 설정의 포트를, 시작 화면은 주소와 포트를 초깃값으로 씁니다. 화면에서 바꾼 값으로 실행하며 연결 시도 제한은 기본 5초입니다. 접속 후 무응답 감지(6초)와는 별개입니다.

### 5-2. `.gitignore`에 넣은 것

| 항목 | 이유 |
|---|---|
| `out/`, `*.class` | 빌드하면 언제든 다시 생기는 결과물(JAR도 `out/` 안에 생성) |
| `.idea/`, `*.iml`, `.vscode/`, `.project`, `.classpath`, `.settings/`, `/.metadata/` | 사람마다 다른 IDE 설정. 올리면 서로 충돌함 |
| `config.local.properties` | 개인 설정(`.env` 역할) |
| `logs/` | 서버 실행 기록(`server-날짜.log`)과 게임 결과(`results.csv`) |
| `records/` | 닉네임을 UTF-8로 URL 인코딩한 `.txt` 기록 파일. 1P·2P별 최고와 최근 10건 표시 |
| `/notes/`, `.aider*` | 수업 자료, 개인 작업 파일 |

### 5-3. 서버 운영

서버 관리 창의 명령칸에서 `status`는 접속자와 게임방 현황, `help`는 명령 목록을 보여 줍니다. `quit`는 접속자에게 종료를 알리고 서버를 닫습니다.

실행 폴더의 `logs/server-yyyy-MM-dd.log`에는 시각과 접속·준비·경기·종료 내역이 남습니다. `logs/results.csv`에는 결과 한 건을 `일시,혼자 또는 경쟁,승자 슬롯,참가자 기록`으로 추가합니다. 참가자 기록은 `닉네임:만족도:판매수:골드:다녀간수`이고 두 명이면 세미콜론으로 잇습니다. 로그에 접속 주소나 닉네임이 남으므로 제출 파일에서는 제외합니다.

---

## 6. 프로젝트 구조

```text
bunsik-tycoon/
├─ BunsikTycoon/src/bunsik/
│  ├─ chat/            ← 독립 채팅 검증용 ChatServerMain, ChatClientMain
│  ├─ tools/           ← ConsoleClient, StoreSimulation
│  ├─ common/          ← 서버와 클라이언트가 함께 쓰는 "계약서"
│  │  ├─ MessageType.java
│  │  ├─ Message.java
│  │  ├─ StoreSnapshot.java
│  │  ├─ StoreInfo.java
│  │  ├─ CustomerType.java
│  │  ├─ EffectType.java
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
│     ├─ JavaChatClientMain.java, JavaChatClientView.java
│     ├─ RecordBook.java, SoundPlayer.java
│     ├─ ui/           ← 화면과 입력 처리
│     │  ├─ ChatPanel.java, Emoticons.java
│     │  ├─ GameDialog.java, RecordsDialog.java, SoundDialog.java
│     │  ├─ ShopPanel.java
│     │  ├─ GameFrame.java
│     │  ├─ TitlePanel.java
│     │  ├─ LobbyPanel.java
│     │  ├─ GamePanel.java
│     │  ├─ KitchenOverlay.java
│     │  ├─ ResultPanel.java
│     │  └─ UiKit.java
│     └─ render/       ← 식당 그림과 이동 애니메이션
│        ├─ ChefWalk.java, CustomerWalkAnimator.java
│        ├─ DowntownInterior.java
│        ├─ StoreRenderer.java
│        └─ Sprites.java
├─ BunsikTycoon/resources/ ← fonts/, food/, sprites/, emoticons/, sounds/
├─ BunsikTycoon/test/  ← 자동 테스트(`~Test` 클래스, CI에서 모두 실행)
├─ .github/workflows/ci.yml ← PR과 main 병합 시 빌드, 테스트
├─ docs/               ← screenshots/final/ 제출 화면, 이전 시안과 비교 자료
├─ build-jar.cmd, run-server.cmd, run-client.cmd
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
| `ChatMessages.java` | 채팅 본문 검증, 발신자 정보 조립과 표시 |
| `CustomerType.java`, `EffectType.java` | 손님 세 유형과 효과 종류 |
| `StoreSnapshot.java` | 식당 하나의 "지금 상태" 전체(시간·점수·캐릭터·테이블·대기줄)와, 이를 STATE 메시지로 바꾸고 되돌리는 코드. |
| `Menu.java` | 메뉴 5종의 이름, 조리 시간, 가격. 받침에 맞는 조사(을/를)도 붙여 줍니다. |
| `TableState.java` | 테이블 상태 흐름: 비어 있음 → 주문 대기 → 음식 대기 → 식사 중 → 빈 그릇. |
| `GameConfig.java` | 제한 시간, 인내심, 식사 시간 같은 **밸런스 숫자 모음**. |
| `DifficultyConfig.java` | 단계 시작 시각, 단계별 메뉴 수, 손님 간격, VIP 확률과 VIP 인내심, 가격 배수. |
| `UpgradeType.java` | 상점 강화 종류, 단계별 가격, 이동, 조리 배율(서버 판정과 화면 이동이 같은 값 사용). |
| `StoreInfo.java` | STATE 보조 정보(단계, 손님 유형, 강화 단계, 콤보)를 STORE_INFO 메시지로 바꾸고 되돌리는 코드. |
| `StoreLayout.java` | 식당 배치도(테이블·대기줄·부엌 좌표)와 "가까이 있는지" 판정, 조리대 칸 안으로 못 들어가게 막는 이동 계산. 서버의 판정과 클라이언트의 그리기가 같은 좌표를 씁니다. |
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
| `game/Chef.java` | 플레이어 캐릭터의 서버 쪽 상태(위치, 방향, 양손의 음식·그릇). |
| `game/CustomerSchedule.java` | 손님 "예약 명단". 2P에서는 두 식당에 같은 씨앗값을 줘서 똑같은 손님이 오게 합니다. |

**`client` · 클라이언트**

| 파일 | 역할 |
|---|---|
| `ClientMain.java` | 클라이언트 시작점. |
| `NetworkClient.java` | 서버 접속, 보내기, 받기 전담. 받은 메시지는 `SwingUtilities.invokeLater`로 화면 스레드에 넘깁니다. |
| `JavaChatClientMain.java`, `JavaChatClientView.java` | 수업 방식의 별도 채팅 창. 게임 연결에는 사용하지 않습니다. |
| `RecordBook.java`, `ui/RecordsDialog.java` | 닉네임별 결과 저장과 모드별 기록 조회 |
| `SoundPlayer.java`, `ui/SoundDialog.java` | 배경음·효과음 재생 요청과 설정 창 |
| `ui/ChatPanel.java`, `ui/Emoticons.java` | 대기실·경기 채팅 입력, 코드와 PNG 대응 |
| `ui/GameDialog.java` | 도움말과 게임 나가기 확인창 |
| `ui/GameFrame.java` | 시작 → 대기실 → 게임 → 결과 화면을 `setContentPane`으로 전환하고, 서버 메시지를 알맞은 화면에 전달합니다. |
| `ui/TitlePanel.java` | 시작 화면(닉네임·IP·포트 입력, 모드 선택). |
| `ui/LobbyPanel.java` | 2P 대기실 화면(입장 표시, 준비 버튼). |
| `ui/GamePanel.java` | 게임 화면. 키보드 이동, 위치 전송, 상단 표시줄, 화면 반 나누기, 안내 문구, 카운트다운. |
| `ui/KitchenOverlay.java` | 조리대별 남은 시간과 완성 상태를 그리며, 빈손이 있으면 왼쪽 벽에 붙은 셰프의 발 높이에 해당하는 조리대를 노란색으로 강조합니다. |
| `ui/ResultPanel.java` | 결과 화면(승패와 성적표). |
| `ui/ShopPanel.java` | 골드 상점 창. 보유 골드와 강화 단계에 따라 구매 버튼을 표시하고, 키보드 포커스를 게임 화면에 남깁니다. |
| `ui/UiKit.java` | 분식집 색상표, 한글 글꼴 고르기, 둥근 버튼, 입력창 꾸미기. |
| `render/StoreRenderer.java` | 스냅샷 하나로 식당 전체를 그립니다(내 식당·상대 식당 공통). 위아래 겹침 순서와 "SPACE 서빙하기" 같은 안내도 여기서 그립니다. |
| `render/Sprites.java` | 바닥, 벽, 메뉴판, 입구, 부엌, 테이블, 음식, 캐릭터, 손님, 인내심 바 등을 그리며 위치별 음식 PNG를 읽습니다. |
| `render/ChefWalk.java`, `render/CustomerWalkAnimator.java` | 셰프의 걸음과 손님 이동을 화면에서 표현합니다. |
| `render/DowntownInterior.java` | 별도 ZIP을 지정한 실험용 인테리어를 읽습니다. |

`chat/`의 두 클래스는 [독립 채팅 실습](SPEC.md#43-채팅-규약과-실행-방법)에, `tools/`의 두 클래스는 콘솔 접속과 식당 규칙 모의 실행에 사용합니다.

---

## 7. 전체 구조와 흐름

### 7-1. 서버 중심 구조

```mermaid
flowchart TB
    subgraph Client["클라이언트 (각 노트북)"]
        UI["GamePanel<br/>키보드·마우스 입력<br/>화면 그리기"]
        NC["NetworkClient<br/>송신·수신 스레드"]
        UI -- "MOVE · INTERACT · COOK · CHAT<br/>(요청)" --> NC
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
    GR -- "STORE_INFO · STATE · TOAST · GAME_OVER" --> CH1 & CH2
```

두 클라이언트는 서로 소켓을 열지 않습니다. 예를 들어 셰프가 주문을 받을 때 클라이언트는 테이블 번호 대신 **현재 좌표**를 보냅니다. 서버가 `StoreLayout`으로 가까운 테이블을 찾아 주문 대기 중인지 확인하고, 두 화면에 같은 주문을 보냅니다. 1P는 식당 하나로 이 과정을 진행합니다.

내 셰프는 입력에 바로 반응하도록 클라이언트에서 먼저 이동합니다. 서버는 `MOVE`와 `INTERACT`에 대해 마지막 위치부터 갈 수 있는 거리(강화 반영 속도 × 경과 초 × 1.5 + 40, 경과 시간 최대 0.5초)를 검사하고 초과 요청은 무시하고 로그에 남깁니다.

### 7-2. 스레드 구성

| 위치 | 스레드 | 하는 일 |
|---|---|---|
| 서버 | `accept` | `ServerSocket.accept()`로 접속을 기다림 |
| 서버 | `client-N` (접속자마다 1개) | 그 사람의 메시지를 읽어 대기실·게임방에 전달, 6초 무응답 감지 |
| 서버 | `game-room` (게임방마다 1개) | 카운트다운, 0.1초 게임 시계, 상태 계산과 전송 |
| 서버 | `heartbeat` | 2초마다 모든 접속자에게 PING 전송 |
| 서버 | Swing 화면 스레드(EDT) | 관리자 창 로그 표시, 관리 명령 입력 |
| 클라이언트 | Swing 화면 스레드(EDT) | 입력 처리, 이동, 그리기 (`javax.swing.Timer` 입력 주기 40ms) |
| 클라이언트 | `game-receiver` | 서버 메시지를 받아 화면 스레드로 넘김 |
| 클라이언트 | `game-sender` | 접속과 메시지 전송(오래 걸릴 수 있어 화면이 멈추지 않게 따로) |
| 클라이언트 | `client-heartbeat` | 2초마다 서버에 PING 전송 |

수업의 다중 접속 채팅처럼 한 사람이 입력하지 않아도 다른 사람의 데이터를 받을 수 있도록 소켓마다 읽는 스레드를 둡니다. 같은 연결로 보내는 한 줄이 섞이지 않도록 서버는 송신을 동기화하고, 클라이언트는 송신 작업을 순서대로 처리합니다. 받은 결과는 `SwingUtilities.invokeLater`로 EDT에 넘깁니다.

대기실에서는 입장·준비 변경을 동기화합니다. 영업 중에는 수신 스레드가 행동을 `ConcurrentLinkedQueue`에 넣고 게임방 스레드가 차례로 꺼냅니다. 손님과 조리 시간도 이 스레드가 갱신합니다. 정지 중에는 게임 시계가 멈추지만 상태 전송과 연결 확인은 이어집니다. 퇴장 시 소켓을 닫고 연결에 쓰던 작업을 정리하며, 판이 끝나면 게임방의 반복 실행도 끝냅니다.

### 7-3. 한 판의 흐름 (2P)

```mermaid
sequenceDiagram
    participant A as 클라이언트 A
    participant S as 서버
    participant B as 클라이언트 B
    Note over S: 서버 시작 후 accept 대기
    A->>S: HELLO (VERSUS)
    S-->>A: WELCOME, LOBBY
    B->>S: HELLO (VERSUS)
    S-->>B: WELCOME, LOBBY
    S-->>A: LOBBY 갱신
    A->>S: READY true
    B->>S: READY true
    S-->>A: START, 식당별 초기 상태, COUNTDOWN
    S-->>B: START, 식당별 초기 상태, COUNTDOWN
    loop 영업 중 100ms마다
        opt 입력이 있을 때
            A->>S: MOVE, COOK 또는 INTERACT
            B->>S: INTERACT 후 필요하면 SERVE
        end
        S->>S: 요청 처리와 식당별 규칙 계산
        S-->>A: 두 식당의 STORE_INFO와 STATE
        S-->>B: 두 식당의 STORE_INFO와 STATE
    end
    S-->>A: GAME_OVER 후 LOBBY
    S-->>B: GAME_OVER 후 LOBBY
```

- 대기실과 경기 중에는 같은 연결로 `CHAT`을 주고받습니다. 게임에서 채팅창을 접었다가 `Enter`로 다시 열 수 있습니다. 1P와 결과 화면에는 채팅 입력이 없습니다.
- 2P 결과에서 **대기실로**를 누르면 연결을 유지한 채 다시 준비할 수 있습니다. 1P는 대기실을 건너뛰고 결과에서 **다시 하기**를 누르면 같은 설정으로 재접속합니다.
- 대기 중 나가면 남은 사람에게 목록을 갱신합니다. 카운트다운 중 상대가 끊기면 결과 없이 취소하고 대기실로 돌아갑니다. 영업 중에는 일시정지와 안내 후 3초 뒤 남은 사람이 이깁니다.

### 7-4. 통신 규칙

게임 서버와 클라이언트는 TCP 연결 하나로 **UTF-8 한 줄**씩 주고받습니다. `Message.encode()`가 `종류|값1|값2`를 만들고 송신 측이 줄바꿈 후 `flush()`합니다. 수신 측은 `readLine()`으로 한 줄을 읽어 `Message.parse()`로 나눕니다. 값 속 `|`, CR, LF는 공백으로 바뀌며 끝의 빈 칸도 필드로 셉니다.

C는 클라이언트, S는 서버입니다. 아래는 **메시지 이름을 뺀 필드 수와 전송 순서**입니다. 숫자는 10진 정수(시간은 별도 표시가 없으면 `long` 밀리초, 나머지는 `int`), 참·거짓은 `true` 또는 `false`입니다. 접속번호는 서버에서 1부터 발급하고, 식당 슬롯은 한 판 안에서 0 또는 1입니다.

| 방향 | 종류 | 수 · 필드 순서 | 언제 보내고 어떻게 처리하나 |
|---|---|---|---|
| C→S | `HELLO` | 2 · 닉네임, 모드 | 접속 후 `SOLO`는 바로 방으로, `VERSUS`는 대기실로 갑니다. 서버는 이름을 최대 10자로 제한합니다. |
| S→C | `WELCOME` | 1 · 접속번호 | 첫 인사에 번호를 돌려줍니다. 대기실 입장은 별도로 확인합니다. |
| S→C | `REJECT` | 1 · 이유 | 대기실이 꽉 찼거나 경기 중이면 사유를 보여 주고 처음으로 돌아갑니다. |
| S→C | `LOBBY` | 1~2 · 참가자별 `번호:닉네임:준비여부` | 입장·퇴장·준비 변경·경기 후 대기실을 갱신합니다. |
| C→S | `READY` | 1 · 준비여부 | 준비 또는 취소합니다. 두 명 모두 준비하면 시작합니다. |
| S→C | `START` | 4 · 내 슬롯, 인원, 이름0, 이름1 | 내 식당과 상대 식당을 구분합니다. 1P의 이름1은 `-`입니다. |
| S→C | `COUNTDOWN` | 1 · 남은 초 | 3, 2, 1, 0 순으로 보냅니다. 0과 내 식당 상태가 준비되면 조작할 수 있습니다. |
| C→S | `MOVE` | 3 · x, y, 왼쪽보기 | 이동하거나 조리 직전에 보냅니다. 서버가 이동 가능한 거리인지 검사합니다. |
| C→S | `INTERACT` | 2 · x, y | `SPACE`를 누른 위치와 식당 상태로 주문·픽업·서빙·회수·설거지·폐기를 판정합니다. |
| C→S | `COOK` | 1 · 메뉴 | 직전 `MOVE`로 보낸 위치에서 해당 조리대가 비어 있으면 조리를 시작합니다. |
| S→C | `COOK_DONE` | 1 · 메뉴 | 해당 식당에 완성을 알립니다. 픽업 전까지 조리대에 남습니다. |
| C→S | `SERVE` | 1 · 손 번호 | 양손 모두 주문과 같은 음식일 때 고른 손입니다. 서버가 위치와 주문을 다시 확인합니다. |
| C→S | `DISCARD` | 1 · 손 번호 | 쓰레기통에서 양손 모두 음식일 때 선택한 음식을 버리고 골드를 뺍니다. |
| C→S | `BUY` | 1 · 강화 종류 | `MOVE_SPEED`, `COOK_SPEED`, `TABLE` 중 하나입니다. 서버가 가격·한도와 잔액을 확인합니다. |
| C→S | `PAUSE` | 1 · 정지여부 | 1P 영업 중 정지(true)·재개(false)를 요청합니다. |
| S→C | `PAUSE` | 1 · 정지여부 | 서버의 변경 결과를 반영합니다. 2P에서는 상대가 영업 중 끊겼을 때 true를 받습니다. |
| C→S | `CHAT` | 1 · 본문 | 2P 대기실이나 경기에서 보냅니다. 서버가 본문을 검사합니다. |
| S→C | `CHAT` | 3 · 접속번호, 닉네임, 본문 | 서버가 발신자 정보를 붙여 보낸 사람을 포함한 같은 대기실·게임방에만 전달합니다. |
| S→C | `STORE_INFO` | 8 · 슬롯, 단계, 테이블 유형 목록, 줄 유형 목록, 이동 레벨, 요리 레벨, 테이블 레벨, 콤보 | 각 식당의 `STATE` 직전에 손님 표시와 강화 정보를 보냅니다. |
| S→C | `STATE` | 14 · 슬롯, 남은 시간, 골드, 다녀간 수, 판매 수, 만족도, x, y, 왼쪽보기, 왼손, 오른손, 조리대, 테이블, 줄 | 시작 직후와 영업 중 매 100ms에 방 전체로 식당별 한 줄을 보냅니다. |
| S→C | `EFFECT` | 2 · 효과 종류, 값 | 해당 식당에서 발생한 사건에 맞춰 표시·소리 처리를 요청합니다. |
| S→C | `TOAST` | 1 · 안내 문구 | 행동 실패나 종료 등을 알립니다. 화면에서 중복 주문 안내는 걸러냅니다. |
| 양방향 | `PING` | 0 · 없음 | 양쪽이 각각 2초마다 보냅니다. 별도 응답 없이 6초간 아무 데이터도 읽지 못하면 연결 종료로 봅니다. |
| C→S | `LEAVE` | 0 · 없음 | 정상 퇴장 시 보내고 연결을 닫습니다. 서버가 대기실 또는 방에서 정리합니다. |
| S→C | `GAME_OVER` | 2+인원 · 승자, 인원, 슬롯별 `이름:만족도:판매수:골드:다녀간수` | 결과를 표시합니다. 승자는 1P −2, 무승부 −1, 그 외 승자 슬롯입니다. |

**손 선택과 상태 읽기**

- `INTERACT` 한 번으로 처리할 수 있으면 손 번호를 보내지 않습니다. 선택이 필요할 때만 이어서 `SERVE`나 `DISCARD`를 보냅니다. 0은 왼손, 1은 오른손이며 `SPACE`로 취소하면 추가 전송이 없습니다. `OPEN_KITCHEN`은 예전 열거형에만 남아 현재 게임에서는 주고받지 않습니다.
- 메뉴 코드는 `TTEOKBOKKI`, `GIMBAP`, `SUNDAE`, `TWIGIM`, `EOMUK`입니다. 손에는 메뉴 또는 `DISH`(빈 그릇), `-`(빈손)가 옵니다. 조리대는 메뉴 순으로 `메뉴:남은시간`을 쉼표로 잇습니다. 0은 완성, 대기 중인 메뉴는 생략하며 전부 비었으면 `-`입니다.
- 테이블은 4~6개의 `상태:메뉴:인내심:골드:외형`을 쉼표로 잇습니다. `EMPTY → WAITING_ORDER → WAITING_FOOD → EATING → DIRTY` 순이고 메뉴는 음식 대기·식사 중에만 보이며 그 외에는 `-`입니다. 인내심은 주문·음식 대기 중 0~1000(천분율), 그 외 −1입니다. 외형은 0~23이며 손님이 없으면 0입니다.
- 대기줄은 최대 3명의 `인내심:외형`입니다. `STORE_INFO`의 두 유형 목록도 같은 위치 순으로 일반 0(빈자리 포함), VIP 1, 느긋함 2를 쉼표로 잇습니다. 빈 줄은 두 메시지 모두 `-`입니다.
- `STATE`의 다녀간 수는 식사를 마쳤거나 화가 나서 떠난 손님 수, 판매 수는 서빙한 수입니다. 만족도는 평가 전 −1입니다. `StoreSnapshot`은 예전 15필드도 읽지만 현재 송신은 14필드입니다.
- `EFFECT`의 값은 `GOLD` 획득액, `PENALTY` 실제 차감액, `STAGE` 단계, `ANGRY` 0, `ORDER`·`SERVE` 테이블 번호(1부터), `BUY` 구매액입니다.
- 채팅은 치환과 앞뒤 공백 제거 후 Java `String.length()` 기준 1~200입니다. 이모티콘은 `:smile:`, `:cry:`, `:heart:`, `:broken_heart:`, `:fire:`, `:trophy:`를 본문에 넣습니다. 클라이언트가 그림으로 바꾸며 PNG가 없으면 코드를 표시합니다.

**전송 예시** · 각 줄은 독립된 메시지입니다. 처음 네 줄은 입장 과정, 다음 두 줄은 빈 식당 상태, 나머지는 영업 중 서로 다른 시점의 예입니다.

```text
HELLO|주흔|VERSUS
WELCOME|1
LOBBY|1:주흔:false|2:차민:true
READY|true
STORE_INFO|0|1|0,0,0,0|-|0|0|0|0
STATE|0|180000|0|0|0|-1|430|265|false|-|-|-|EMPTY:-:-1:0:0,EMPTY:-:-1:0:0,EMPTY:-:-1:0:0,EMPTY:-:-1:0:0|-
MOVE|550|142|false
COOK|TTEOKBOKKI
COOK_DONE|TTEOKBOKKI
SERVE|0
DISCARD|1
BUY|TABLE
CHAT|오늘도 화이팅! :smile:
CHAT|1|주흔|오늘도 화이팅! :smile:
PING
PAUSE|true
GAME_OVER|-2|1|주흔:84:21:742:25
```

---

## 8. 밸런스 조절하기

기본값은 `BunsikTycoon/src/bunsik/common/`에 있습니다. 서버와 클라이언트가 같은 값을 쓰도록 함께 빌드합니다. 아래 상수는 `GameConfig.java`에서 확인할 수 있습니다.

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
| `PLAYER_SPEED` | 230 | 초당 기본 이동 거리 |
| `INPUT_TICK_MS` | 40 | 이동 입력 처리 간격 |
| `COMBO_WINDOW_MS`, `COMBO_TIP_STEP`, `COMBO_TIP_MAX` | 20000, 0.1, 0.5 | 연속 서빙 제한 시간과 팁 증가폭·상한 |
| `DISCARD_PENALTY_RATE` | 0.3 | 폐기 벌점 비율 |
| `STAR_SATISFACTION` | 50, 70, 85 | 기록의 별 1~3개 기준 |

- `Menu.java`의 가격·조리 시간은 3-4, `DifficultyConfig.java`의 단계·방문 주기·손님별 배율은 3-5, `UpgradeType.java`의 강화 비용과 배율은 3-6 표에 정리했습니다.
- 실제 팁과 만족도 계산은 `server/game/Store.java`, 2P 승패는 `server/GameRoom.java`의 `compare`에서 확인합니다. 만족도와 판매 수가 모두 같으면 남은 골드와 관계없이 비깁니다.

---

## 9. MVP 범위와 앞으로 할 일

### 9-1. MVP 목표와 최종 구현

- [x] 서버 1개 + 클라이언트 2개 소켓 구조, 접속자별 스레드, 게임방 단일 루프
- [x] 1P(혼자 하기)와 2P(경쟁 하기). 1P도 서버를 거쳐 같은 코드로 동작
- [x] 2P 대기실: 실시간 입장 표시, 준비 버튼, 정원 2명, 3초 카운트다운
- [x] 핵심 영업 흐름: 주문 → 조리대에서 키보드로 조리·픽업 → 서빙 → 식사 → 치우기·골드
- [x] 단일 인내심 바(입장~서빙), 표정 변화, 화난 손님 퇴장
- [x] 상단 표시줄의 실제 서버 값 표시(골드·손님·판매·만족도·시간)
- [x] 2P 화면 반 나누기, 상대 식당 실시간 표시, 숨기기(`H`)
- [x] 같은 손님 일정과 만족도 기준 승패, 결과 화면
- [x] 코드로 그린 분식집 미리보기에서 출발해 도트 그림과 음식 일러스트 적용

초기에는 마우스로 메뉴를 끌어 놓는 방식을 계획했습니다. 최종 버전은 식당 안에서 여러 조리대를 동시에 쓰고 두 손으로 운반합니다. 여기에 골드 상점, 손님 유형, 콤보, 폐기 벌점, 채팅과 닉네임별 기록이 추가됐습니다.

### 9-2. 앞으로 할 일과 개발 기록

- [x] **최종 제출 문서와 화면 정리 (#45, 주흔 jh)** · README 1~10, SPEC 4, #69 반영 화면
- [x] **영업 규칙과 기록 (#63, 차민 cm)** · 느긋한 손님, 콤보와 폐기 벌점, 만족도 비교, 기록·소리 설정 창
- [x] **조리대 강조 (#67, 차민 cm)** · 빈손일 때 가까운 조리대 표시. 음식과 강조 테두리 순서는 #69에서 조정
- [x] **단일 PC 검증** · Windows, JDK 21에서 `build-jar.cmd`와 `verify-game.cmd`(기반 검사 포함 9개) 성공. 별도로 `test/`의 `*Test.java` 전체 22개를 컴파일해 실행했고 모두 통과했습니다. 실행 스크립트로 두 창을 열고, 같은 PC에서 JAR의 게임 화면과 서버를 연결해 1P·2P 진입과 채팅 수신을 확인했습니다.
- [ ] 두 노트북에서 전체 영업과 재경기, 한글 입력기와 연결 끊김 확인(9-3)
- [x] **효과음과 배경 음악 (#70, 차민 cm)** · 효과음 12종, 시작 화면, 경쟁 대기실, 게임 1단계, 2단계, 3단계, 결과 화면 배경 음악 6곡. JAR에 `sounds/*.wav` 포함
- [x] **상점과 대기실 다듬기 (#74~#76, 차민 cm)** · 상점 창을 도움말과 같은 모양으로 바꾸고 숫자 키 `1` `2` `3` 강화 추가, 1P 나가기 확인 중 음소거, 게임 후 대기실 채팅창 표시, 대기실 요리사를 게임 속 그림으로 통일
- [x] **최종 코드 주석 정리 (#77 차민 cm, #78 주흔 jh)** · 영어와 개발 경위 주석을 정리하고 스레드 경계, 메시지 형식, 판정 기준을 설명하는 주석으로 보완
- [ ] 팀원별 시연 영상 준비

<details>
<summary>이전 단계별 담당 기록과 당시 검증 범위</summary>

- [x] **메뉴판 전용 일러스트 (주흔 jh)** — [세 버전 비교](docs/menu-illustration-preview.html) · [실제 게임 캡처](docs/menu-illustration-game.png)

- [x] **음식 픽셀아트 (주흔 jh)** — [게임 캡처](docs/food-design-game.png) 및 [다섯 메뉴의 용도별 비교](docs/food-design-preview.html) (다운로드 후 브라우저로 열기)

- [x] **식당·셰프·손님·음식 도트 통일 (주흔 jh)** — [플레이 화면과 이동 비교 및 실행 방법](docs/downtown-interior-preview/)

- [x] **1P 식당 도트 시안 (주흔 jh)** — [무료판 배경과 기존 화면 비교](docs/downtown-interior-preview/)

- [x] **게임 화면 문구 정리 (주흔 jh)**: 반복 주문 알림을 화면에서 숨기고 실제 닉네임의 식당 제목과 1P·2P 키 도움말을 정리. 상단 손 정보와 2P 상대 통계 문구를 제거하고 2P 식당 그림을 제목 바 바로 아래에 배치. Swing 화면 캡처와 자동 검증 완료.

- [x] **v2 게임 화면 배치 (주흔 jh)**: 동일 STATE·1200×700 `GamePanel` 렌더링을 v2와 비교해 테이블 위치, 셰프 크기, 조리 패널과 실제 상호작용 좌표를 조정. 비교 결과는 `docs/screenshots/v2-comparison.md`에 기록.

**2주차 담당 작업 (11/11~11/17)**
- [x] **A3 공통 게임 계약 (주흔 jh)**: 기존 README·SPEC 기준 합의 완료. 메뉴·상태·설정·좌표·STATE 왕복 변환 구현
- [x] **A4 게임 화면 (주흔 jh)**: 스크린샷 기반 임시 상태 표시, 이동·경계·안내, 비동기 네트워크. 렌더링·루프백 소켓 검증 완료. 접속/상태 대기 분리와 실패·재시도 검사 보완
- [x] **A5 1P 흐름 (주흔 jh)**: 조리대 접근과 키보드 조작·조리·서빙·폐기·결과·다시 하기. 메뉴별 독립 조리, 픽업, 양손 운반과 설거지통 구현. 1P 전체 수동 검증은 9-3에 별도 표시
- [x] **A6 2P 경쟁 화면 (주흔 jh)**: 준비·취소, 시작 입력 잠금, 슬롯별 화면, 상대 식당 표시 전환, 서버 결과와 같은 연결로 대기실 복귀. 두 노트북과 실제 키보드 검증은 아래 실전 테스트에서 확인

**1차 기반 구축**
- [x] **채팅 기반 (주흔 jh)**: CHAT 규약·독립 서버·클라이언트 구현, 두 소켓 자동 검증 완료. 이후 게임 화면에 연동
- [x] **공통 메시지·설정 (주흔 jh)**: `MessageType`, `Message`, `AppConfig`, 설정 파일 구현 및 Java 21 대상 컴파일·자동 검증 완료. 이후 단일 PC에서 서버와 두 클라이언트 통신 확인

**제안서 기능과 추가 검증**
- [ ] **2P H키 실전 확인**: 키를 길게 눌렀을 때 한 번만 전환되는지, 상대 식당 버튼 사용 후 이동·SPACE가 동작하는지 실제 키보드로 확인
- [x] **게임 중 채팅 (주흔 jh)**: 기존 `CHAT` 규약으로 대기실·2P 게임방 채팅 중계, `Enter` 입력·전송 후 게임 조작 포커스 복귀와 채팅창 접기 구현. 자동 검사와 화면 확인 완료. 두 노트북 교차 검증 대기
- [x] **이모티콘 채팅 (주흔 jh)**: `:smile:`(웃는 얼굴), `:cry:`, `:heart:`, `:broken_heart:`, `:fire:`, `:trophy:` 순서로 기존 CHAT 본문에 담아 대기실·게임 채팅에 이미지로 표시. 허용되지 않은 코드는 전송 거절, 누락된 이미지는 코드 텍스트로 표시. 자동 검증 완료, 두 노트북 화면 확인 대기
- [x] **정식 연결 끊김 처리 (차민 cm)**: 영업 중 상대 끊김은 정지와 안내 후 남은 사람 승리, 카운트다운 중 끊김은 경기 취소와 대기실 복귀, 1P 일시정지(`P`), 서버 종료 안내, 2초 PING과 6초 무응답 감지
- [x] **서버 로그 정식화 (차민 cm)**: 시간 표시, 파일 저장, 게임 결과 기록, 관리자 명령(`status`, `help`, `quit`). 자동 검증 통과, 두 노트북 운영 검증은 별도 진행
- [x] **단계별 난이도 (차민 cm)**: 0, 60, 120초에 단계 상승, 단계별 메뉴 수와 손님 간격을 `DifficultyConfig`로 관리, 2P 두 식당 같은 기준
- [x] **VIP 손님 (차민 cm)**: 인내심 60%, 가격 2배. 서버는 STORE_INFO로 전송, 화면에는 왕관과 인내심 바로 표시
- [x] **골드 상점·아이템 (차민 cm)**: 이동 속도, 요리 속도, 테이블 추가(최대 6개). `B`키 상점 창, 구매 검증과 골드 차감은 서버

**그래픽·편의**
- [x] **조리대별 픽업 판정 범위 (주흔 jh)**: 각 메뉴 조리대의 발바닥 판정 영역과 폐기·싱크대 위치를 조정하고, 다섯 메뉴 가장자리 픽업과 화면 안쪽 싱크대 상호작용을 자동 검증
- [x] **#44 픽셀 식당 그림과 메뉴판 확대 (주흔 jh)**: v2 시안을 열어 대조한 뒤 개별 요리사·테이블·의자·표정별 손님 이미지를 제작하고 메뉴판·조리대 음식 그림을 확대. 1P·2P Swing 실행 화면 캡처와 리소스 누락 대체 그림 검증 완료. 시안과 실행 화면 비교는 [이 이미지](docs/screenshots/issue-44-reference-vs-running.png)에 기록
- [x] **게임 화면 도움말·나가기 확인 (#43, 주흔 jh)**: 화면 안내를 간소화하고 시작·대기실·게임 도움말과 ESC 확인창을 추가. 1P 확인 중에는 서버 PAUSE를 요청하고 2P 영업 시간은 계속 진행하도록 구현. Java 21 자동 검증 완료, 두 노트북 수동 확인 대기
- [x] **픽셀 음식·폰트 적용 (주흔 jh)**: `docs/food-layout-preview/`를 시각 기준으로 독립 음식 PNG 5종을 새로 생성하고 메뉴판·조리대·말풍선·테이블·손·시작 화면에 연결. DOS명조와 음식 PNG를 실행 리소스·JAR에서 로드하고 단일 PC 화면을 확인함. PNG는 이번 작업에서 생성한 시안이며 별도 최종 승인본으로 표시하지 않음
- [x] **A9 게임 그래픽 리소스 (주흔 jh)**: 기존 식당 그림을 유지하며 직접 제작한 손님 다리 2프레임과 화면 전용 입구→대기줄→테이블 이동 애니메이션 적용. 클래스패스·JAR·누락 리소스 검증 완료
- [x] **음식 배치 시안 (주흔 jh)**: v2 식당 화면의 음식·조리 상태 아이콘을 유지하고 싱크대·쓰레기통 배치만 수정한 미리보기와 필요 리소스를 `docs/food-layout-preview/`에 보관. 이후 실행 리소스에 반영
- [ ] **나머지 그림의 이미지 교체**: 음식·요리사·테이블·손님은 개별 PNG로 교체했음. 식당 배경 등 남은 Java2D 그림의 이미지화는 별도 범위. 이미지 출처와 라이선스는 아래 표에 기록
- [x] 손님 걷기 애니메이션(STATE의 대기줄·테이블 변화에 따라 화면에서만 보간, 서버 로직 유지)
- [x] 1P 결과 화면에 "다시 하기" 버튼

**품질·제출 준비**
- [ ] 두 노트북 실전 테스트 체크리스트: 동시 행동, 게임 중 창 닫기, 서버 먼저 끄기, 연속 재시작, 학교 와이파이와 핫스팟
- [x] 서버의 위치 검증 강화: 마지막 위치에서 이동 속도로 갈 수 없는 MOVE, INTERACT는 무시하고 로그 기록 (차민 cm)
- [x] **서버 실행창 디자인 (차민 cm)**: 게임 화면과 같은 색상, 글꼴, 버튼. 다른 노트북용 IP 1개만 표시
- [x] **A10 실행 패키징 (주흔 jh)**: Java 21 대상 JAR과 Windows 실행 스크립트·README 안내. JAR의 리소스와 단일 PC GUI 1P·2P 전환·채팅·경기 재시작 검증 완료. 두 노트북 연결과 수동 전체 플레이는 아래 절차로 추가 검증

</details>


### 9-3. 두 노트북 실기기 검증 절차 (주흔·차민)

1. 두 노트북에 Java 21 이상을 준비하고 같은 빌드의 `out\bunsik-tycoon.jar`를 사용합니다. A에서 서버를 켜고 포트 `9999`의 **서버 시작**을 누릅니다. B에서는 A 서버 창에 표시된 LAN IPv4와 포트로 접속합니다. 두 기기가 같은 네트워크에 있는지 확인합니다.
2. A와 B에서 `run-client.cmd`를 실행하고 서로 다른 닉네임으로 **경쟁 하기 (2P)**를 누릅니다. 양쪽 대기실의 이름·준비 표시, 준비 취소, 두 명 준비 후 카운트다운을 확인합니다.
3. 경기에서 각자 이동·`SPACE` 주문/조리/집기/서빙/그릇 치우기를 해 봅니다. 두 화면의 내 식당·상대 식당 값과 손님 입구→대기줄→테이블 걷기 그림을 비교합니다. `H` 길게 누르기와 상대 식당 버튼을 각각 시험합니다.
4. 대기실과 경기에서 한글 채팅, `:smile:` 등 이모티콘 버튼을 양쪽에서 보내고 양쪽에 그림이 보이는지 확인합니다. 채팅 입력 후 이동·`SPACE` 포커스가 돌아오는지도 확인합니다.
5. 한 판을 끝까지 진행해 결과 수치·승패를 확인하고 **대기실로** 돌아가 재준비 후 두 번째 경기를 시작합니다. 1P에서도 한 판을 끝까지 진행해 결과와 **다시 하기**를 확인합니다.
6. 경기 중 한쪽 창 닫기, 서버 먼저 종료, 연속 재시작을 시험하고 안내와 복귀 상태를 기록합니다. 학교 와이파이에서 연결이 막히면 핫스팟에서도 시험합니다. 각 단계의 OS, Java 버전, 네트워크 종류, 결과와 재현 단계를 기록해 담당자에게 전달합니다.

이 절차는 실기기 확인용이며, 현재 저장소의 단일 PC 검증 결과를 두 노트북 검증으로 간주하지 않습니다.

---

## 10. 팀과 사용한 자료

| 이름 | 담당 |
|---|---|
| 이주흔 | 공통 메시지·설정, 클라이언트 화면·조작, 게임 중 채팅·이모티콘, A9 그래픽 리소스, 조리대 판정·식당 도트·메뉴 일러스트, A10 패키징·문서 |
| 문차민 | 게임 서버·방·영업 규칙, 난이도·상점 연동, 서버 로그·관리 명령과 이동 검증, 조리대 강조·콤보·기록·소리 설정, 효과음과 배경 음악 |

초기 역할은 주흔이 공통 규약과 클라이언트, 차민이 서버와 영업 규칙을 맡는 방식이었습니다. 이후에는 상점과 손님 유형처럼 양쪽에서 함께 쓰는 정보와 표시를 맞췄습니다. 위 표는 주 담당 기준입니다.

- **개발 환경**은 Java 21, Swing·Java2D, TCP Socket과 표준 입출력, GitHub입니다. Windows 실행 스크립트와 Ubuntu의 GitHub Actions 검사를 사용합니다.
- **수업 참고 자료**는 12·13강의 채팅 서버와 클라이언트, 여러 접속자 관리, 18강의 예외 처리입니다. 수업 예제의 접속별 수신 구조를 참고했고 게임에서는 UTF-8 한 줄 메시지와 게임방 대기줄을 사용합니다. 개인 수업 자료 폴더 `notes/`는 Git에서 제외합니다.

**그래픽 출처와 사용 위치** · 실행 리소스는 `BunsikTycoon/resources/`에 있습니다. 아래에서 자체 제작과 이미지 생성 도구로 만든 자료를 구분했습니다.

| 자료 | 출처 | 사용 위치 |
|---|---|---|
| 메뉴판 전용 일러스트 5종 | 기존 분식왕 음식과 시안을 참고해 OpenAI 이미지 생성 도구로 새로 제작한 투명 PNG | `BunsikTycoon/resources/food/illustration/` · 기본 메뉴판에서만 사용. 이전 도트 메뉴판은 대체 그림으로 보존 |
| 음식 도트 25장 | 프로젝트 직접 제작. 외부 팩 미사용. [무료판 검토 기록](docs/food-design-preview.html) | 기본 게임의 `BunsikTycoon/resources/food/{station,menu,icon,hand,serving}/`. 기존 5장은 이전 디자인 및 누락 시 대체용 |
| 기본 식당 도트 | 바닥·벽·조리대는 프로젝트에서 Java2D로 그린 그림 | [캐릭터·가구·음식 변경 내역](docs/downtown-interior-preview/) |
| Downtown Eats & Nights FREE v1.0 | [dotplays · itch.io](https://dotplays.itch.io/downtown-eats-and-nights-16x16-top-down-interior-tileset) · 게임 내 수정 및 상업 이용 허용, 에셋 자체 재배포 금지 | [1P 식당 시안](docs/downtown-interior-preview/) 전용 로컬 ZIP. 기본 게임과 저장소에 원본 미포함 |
| DOSMyungjo.ttf | [Damheo Lee의 hurss/fonts](https://github.com/hurss/fonts), [MIT 라이선스와 저작자 고지](BunsikTycoon/resources/fonts/LICENSE.txt) 유지 | `docs/food-layout-preview/fonts/` 원본, `BunsikTycoon/resources/fonts/` 실행 리소스 |
| 음식 PNG 5종 | OpenAI 이미지 생성 도구로 이 프로젝트를 위해 개별 생성. `docs/food-layout-preview/preview.png`는 스타일 참고만 하고 잘라 쓰지 않음 | `BunsikTycoon/resources/food/`의 떡볶이·김밥·순대·튀김·어묵 |
| 요리사·테이블·의자·표정별 손님·손님 다리 PNG | `food-pixel-dosmyungjo-kitchen-v2.png`의 색·시점·픽셀 윤곽을 참고하여 프로젝트 작업 중 Java2D 픽셀 도형으로 개별 제작. 합성 시안을 자르지 않음 | `BunsikTycoon/resources/sprites/`의 `chef-pixel.png`, `table-pixel.png`, `chair-pixel.png`, `customer-*.png` |
| 싱크대·쓰레기통 PNG | 프로젝트 작업 중 생성된 `docs/food-layout-preview/food-layout-assets/`의 개별 PNG를 실행 리소스로 복사 | `BunsikTycoon/resources/sprites/sink-pixel-wide.png`, `trash-pixel.png` |
| 채팅 이모티콘 6종 | 기존 제작 기록상 프로젝트 자체 제작 | `emoticons/`의 PNG와 `Emoticons.java` |

**소리 출처와 사용 위치** · 효과음과 배경 음악은 모두 CC0 자료이고 `BunsikTycoon/resources/sounds/`에 있습니다. 콤보와 요리 완료에는 효과음이 없습니다. 결과 화면 음악은 승패 효과음 뒤에 들리도록 무음에서 3초 동안 커집니다.

| 자료 | 출처 | 사용 위치 |
|---|---|---|
| 효과음 11종 | [512 Sound Effects (8-bit style)](https://opengameart.org/content/512-sound-effects-8-bit-style), Juhani Junkala, CC0 | `BunsikTycoon/resources/sounds/` 골드 획득, 주문 받기, 서빙, 화난 손님, 단계 상승, 카운트다운, 1P 게임 완료, 2P 승리, 2P 패배, 버튼, 상점 구매 |
| 음식 폐기 효과음 | [100 CC0 metal and wood SFX](https://opengameart.org/node/85875), CC0. OGG를 모노 PCM WAV로 변환 | `BunsikTycoon/resources/sounds/penalty.wav` |
| 배경 음악 4곡 | [Chiptune Adventures](https://opengameart.org/content/4-chiptunes-adventure), Juhani Junkala, CC0. 모노 22kHz WAV로 변환 | 경쟁 대기실 `bgm-lobby.wav`, 게임 1단계 `bgm-stage1.wav`, 게임 2단계 `bgm-stage2.wav`, 게임 3단계 `bgm-stage3.wav`(Boss Fight) |
| 배경 음악 | [Overworld Theme](https://opengameart.org/content/overworld-theme-0), CC0. 모노 22kHz WAV로 변환 | 결과 화면 `bgm-result.wav` |
| 배경 음악 | [Flowerbed Fields (Loop)](https://opengameart.org/content/flowerbed-fields-loop), CC0. 모노 22kHz WAV로 변환 | 시작 화면 `bgm-title.wav` |

기본 화면은 `Sprites.java`에서 셰프와 손님의 방향·걸음·표정을 도트로 그립니다. 테이블과 의자 PNG에 테이블 그림을 더하며, 싱크대와 쓰레기통도 코드로 그립니다. `sprites/`의 캐릭터와 설비 PNG는 이전 스타일의 그리기 경로에도 남아 있습니다. `bunsik.downtown`에 직접 ZIP 경로를 지정한 시안은 기본 화면과 구분합니다.

**음식 그림을 읽는 순서** · `Sprites.java`는 메뉴 코드의 소문자를 파일명으로 사용합니다. 기본 메뉴판은 `food/illustration/`을 먼저 읽고 없으면 `food/menu/`의 도트 그림을 씁니다. 조리대는 `station/`, 주문 말풍선은 `icon/`, 셰프 양손은 `hand/`, 식사 중 테이블은 `serving/`입니다. 모두 `food/` 아래에 있습니다. 바로 아래의 기존 5장은 대체 그림으로도 남겨 두었습니다.

[메뉴판 비교](docs/menu-illustration-preview.html)의 C가 최종 버전입니다. [도트 음식 비교](docs/food-design-preview.html)는 이전 단계 자료로, 저장소를 내려받아 브라우저에서 열 수 있습니다.

<sub>본 저장소는 한성대학교 네트워크 프로그래밍 수업 텀프로젝트용입니다.</sub>
