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
