# 음식 배치 시안 (v2 기준)

`index.html`을 브라우저에서 열면 최종 합의 전 미리보기 화면을 볼 수 있다. `preview.png`는 같은 화면을 1642×958로 캡처한 파일이다.

## 범위

- 음식 다섯 종류의 그림, 메뉴판, 손님 말풍선, 조리대 메뉴와 상태 아이콘은 `food-pixel-dosmyungjo-kitchen-v2.png`를 그대로 사용한다.
- 싱크대와 쓰레기통만 `food-layout-assets/`의 별도 PNG로 덮어 표시한다. 원본 v2 화면에 있던 아래쪽 싱크대·쓰레기통은 배경으로 가린다.
- 화면은 검토용 정적 시안이다. 음식 그림과 상태 아이콘은 v2 PNG에 합쳐져 있으므로 개별 이미지 자산은 아니다. 실제 게임 UI·조작·서버 규칙은 이 PR에서 수정하지 않는다.
- `fonts/DOSMyungjo.ttf`는 이 시안의 글꼴을 다른 로컬에서도 확인하고 후속 구현에 쓸 수 있도록 함께 둔다. HTML은 v2 PNG에 합쳐진 글자를 표시하므로 실행 시 폰트 파일을 읽지는 않는다.

## 리소스와 출처

| 파일 | 용도 | 출처·조건 |
|---|---|
| `food-pixel-dosmyungjo-kitchen-v2.png`, `preview.png` | 식당 화면 시안 | 프로젝트 작업 중 생성한 시안 |
| `food-layout-assets/sink-pixel-wide.png`, `food-layout-assets/trash-pixel.png` | 싱크대·쓰레기통 시안 | 프로젝트 작업 중 생성한 이미지 |
| `fonts/DOSMyungjo.ttf` | 후속 UI 구현용 글꼴 | [Damheo Lee의 DOSMyungjo](https://github.com/hurss/fonts), MIT 라이선스 및 저작자 고지: [`fonts/LICENSE.txt`](fonts/LICENSE.txt) |

후속 작업에서 실제 게임에 적용할 때는 `Sprites.java`의 메뉴·조리대·말풍선 표시 위치를 현재 코드와 대조하고, 서버 상태와 키보드 조작은 유지해야 한다. 이 시안의 조리 상태 아이콘은 표시 예시이며 게임 상태를 계산하지 않는다.

## 실제 게임 적용 상태

이 미리보기 PNG를 잘라 게임에 넣지는 않았다. 음식 5종은 시안의 시점·색감·윤곽선을 참고해 `BunsikTycoon/resources/food/`에 독립 PNG로 새로 생성했다. 현재 게임의 메뉴판, 조리대, 손님 주문 말풍선, 테이블 음식, 요리사가 든 음식과 시작 화면 장식은 `Sprites.plate()`를 통해 해당 PNG를 클래스패스에서 읽는다. 조리 중·완료 색과 진행 표시는 실제 서버 상태에 따라 별도로 그린다. 음식 이미지는 이번 작업의 생성 결과이며 이전 미리보기에서 승인된 최종 개별 파일이라는 뜻은 아니다.
