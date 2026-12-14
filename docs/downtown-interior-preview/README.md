# 분식왕 도트 검토

저장소를 내려받아 [index.html](index.html)을 브라우저에서 열면 전체 화면과 양손 이동을 비교할 수 있다.

| 기존 | 전체 도트 · 기본 실행 |
|:---:|:---:|
| [![기존](before.png)](before.png) | [![전체 도트](full.png)](full.png) |
| [![기존 걸음](old-walk.png)](old-walk.png) | [![새 걸음](walk.png)](walk.png) |

## 차민이 실행 순서

1. `design/jh/downtown-interior-preview`에서 JDK 21로 `.\build-jar.cmd` 실행. 이전 JAR을 쓰는 창이 있다면 먼저 종료한다. 기본 화면에는 별도 다운로드가 필요 없다.
2. `.\run-server.cmd`에서 서버 시작 후 다른 창에서 `.\run-client.cmd` 실행. 같은 PC면 127.0.0.1과 포트 9999로 접속한다.
3. 1P에서 방향키로 걷고 Space로 주문 → 조리 → 픽업 → 서빙 → 접시 수거 → 싱크대 순서로 확인한다. 양손 메뉴 구별, 쓰레기통 폐기, 대기 줄의 세로 인내심 막대, 2P 분할 화면 가독성을 봐 주세요.
4. 같은 빌드에서 기존 그림을 다시 보려면 `java "-Dbunsik.classic=true" -jar out/bunsik-tycoon.jar`로 실행한다. 원본 PNG를 모두 보존했다.

## 사용 자료와 확인 범위

| 대상 | 출처 및 사용 조건 | 변경 |
|---|---|---|
| 가게, 가구, 조리대, 싱크대와 폐기통 | 프로젝트에서 [Sprites.java](../../BunsikTycoon/src/bunsik/client/render/Sprites.java)로 직접 제작. 별도 외부 라이선스 없음 | 크림 타일, 분홍 대기 줄, 나무 상판과 갈색 외곽선. 기존 의자 PNG 유지 |
| 셰프와 손님 | 기존 프로젝트 캐릭터를 참고해 직접 제작. 외부 캐릭터 팩 사용 없음 | 26×34 격자, 4방향, 셰프 양발과 중립 자세, 손님 6종과 인내심 표정 3단계 |
| 음식 | [기존 PNG 5종](../../BunsikTycoon/resources/food/)은 프로젝트용 OpenAI 생성 그림. 출처는 [README 10](../../README.md#10-팀과-사용한-자료)에 기록 | 여백을 제거해 56×36으로 축소하고 같은 아이콘을 최근접 이웃으로 표시. 김말이는 현재 메뉴에 없음 |
| 간판, 버튼, 주문창과 글꼴 | 기존 프로젝트 UI, DOS명조 MIT 고지 유지 | 배경 무늬가 간판 아래로 넘어가지 않도록 자름 |

밝은 상판과 테두리 덕분에 음식과 캐릭터가 잘 구분된다. 작은 음식은 세부 묘사가 줄고 사각 가구는 통로가 좁아 보인다. 좌표와 판정은 그대로다.

자동 검증은 `verify-game.cmd`의 이동 입력, 손님 등장과 착석, 조리·메뉴별 픽업·서빙·폐기·싱크대 항목을 포함한다. [WalkCapture](WalkCapture.java)는 같은 상태에서 위치를 바꿔 실제 GamePanel을 그린다. 실시간 키보드 플레이와 두 PC의 2P 검토는 남아 있다.

## 이전 1P 배경 실험 · 선택 사항

| 기존 | Downtown FREE |
|:---:|:---:|
| [![기존 식당](before.png)](before.png) | [![도트 식당](after.png)](after.png) |

이미지를 누르면 1200×700 원본을 볼 수 있다. [V2Capture](../screenshots/V2Capture.java)로 같은 주문과 손님, 조리 상태를 실제 Swing GamePanel에 넣어 캡처했다.

크림색 타일은 기존 체크 바닥보다 밝기 차이가 작아 음식과 빨간 완료 표시가 잘 보인다. 흰 벽과 나무 선반, 컵과 화분은 주방을 구분해 준다. 사각 테이블은 넓고 각져 기존 원형 테이블보다 통로가 좁아 보인다. 실제 이동 범위와 발바닥 판정은 같다.

### 배경 실험만 실행

1. [dotplays의 Downtown Eats & Nights 무료판](https://dotplays.itch.io/downtown-eats-and-nights-16x16-top-down-interior-tileset)을 받아 저장소 루트 기준 `out/asset-download/`에 압축 그대로 둔다.
2. Java 21 환경에서 `.\build-jar.cmd`로 빌드하고 `.\run-server.cmd`에서 서버를 시작한다. 다른 PowerShell 창에서 아래 명령으로 접속해 1P를 선택한다.

```powershell
java '-Dbunsik.downtown=out/asset-download/downtown-eats-and-nights-16x16-top-down-interior-tileset-free.zip' -jar out/bunsik-tycoon.jar
```

3. 방향키로 이동하며 테이블에서 주문을 받고 해당 조리대에서 Space로 조리와 픽업을 한다. 서빙 후 빈 접시를 들고 싱크대에서 Space를 누른다. 기본 실행(`.\run-client.cmd`)과 2P는 기존 화면이다. ZIP을 읽지 못하면 콘솔에 사유를 출력하고 기본 화면으로 돌아간다.

## 출처와 사용 조건

Interiors: Downtown Eats & Nights by dotplays, FREE v1.0. ZIP의 `DowntownEats_FREE/LICENSE.txt`에 따라 무료·상업 게임 및 앱에 수정해 쓸 수 있다. 크레딧은 선택이며 에셋 자체의 재판매·재배포(수정본 포함), 저작자 사칭, 이미지 생성 모델 훈련 및 미세 조정은 금지된다. 저장소에는 게임 캡처만 포함한다.

`tiles/floors`, `tiles/wallface`, `singles/16/`의 `table_rect_S`, `counter_S`, `cups_stack_S`, `plant_small_S` PNG를 최근접 이웃 방식으로 확대한다.
