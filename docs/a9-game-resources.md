# A9 게임 그래픽 리소스 적용 기록

## notes/ 참고와 현재 코드의 차이

- `notes/ShootingGame.java`, `notes/ShootingGame1.java`: 타이머로 화면을 다시 그리고 이미지 프레임을 그리는 방식만 참고했다. 두 파일의 비행기·몬스터·미사일 코드와 `images/...` 파일 경로는 복사하지 않았다. 해당 이미지 파일은 `notes/`에도 없다.
- `notes/a8-emoticon-chat-preview.html`: A8 PNG 배치와 누락 이미지 대체 표시를 확인했다. HTML은 로컬 시뮬레이션이며 게임 화면의 데이터 기준으로 사용하지 않았다.
- `notes/`의 PDF 세 파일은 네트워크·예외 처리 강의 자료로 A9 그래픽 리소스 기준이 아니다.
- 예제는 파일 시스템 상대 경로를 사용하지만 현재 게임은 JAR 실행이 필요하다. `Sprites.image()`의 `getResource()`를 그대로 사용하고, PNG를 클래스패스의 `/sprites/`에 포함시켰다.

## 적용 범위

기존 `Sprites`의 식당, 음식, 요리사, 손님 얼굴·옷과 `StoreRenderer`의 테이블·바닥은 현재 게임에서 이미 동작하므로 유지했다. 새 이미지 두 개는 **움직이는 손님의 다리 자세**에만 쓴다. `GenerateCustomerWalkSprites.java`로 직접 그린 `customer-step-0.png`, `customer-step-1.png`를 사용한다. 정지한 손님은 원래 Java2D 그림을 그대로 사용한다.

`CustomerWalkAnimator`는 클라이언트가 받은 `StoreSnapshot`의 대기줄 순서, 손님 외형 번호, 테이블 상태와 `StoreLayout` 좌표를 비교한다. 새 손님은 입구에서 줄 위치까지, 줄에서 좌석으로 옮겨간 손님은 이전 줄 위치에서 좌석까지 화면에서 보간한다. 걷는 동안 두 프레임을 교대로 표시하고 도착하면 기존 정지 그림을 표시한다. 상대 식당에도 독립적인 표시 상태를 둔다. 기존 서버의 손님 배치·인내심·게임 시간·점수와 `STATE` 필드는 바꾸지 않았다.

현재 `STATE`는 손님별 ID와 실시간 좌표를 보내지 않는다. 같은 외형 번호가 동시에 여럿이면 화면은 이전 줄의 같은 외형을 순서대로 짝짓는다. 이 한계는 **표시 경로**에만 영향을 주며 서버의 실제 대기줄·테이블 상태는 그대로다. 손님별 정확한 이동 경로를 계약에 넣으려면 차민과 `STATE` 변경을 먼저 합의해야 한다.

## 리소스와 실행

- PNG 경로: `BunsikTycoon/resources/sprites/customer-step-{0,1}.png`
- 로딩: `Sprites.image("/sprites/customer-step-0.png")` 등의 클래스패스 `getResource()`
- Windows 개발 빌드: `verify-game.cmd`가 `out/sprites/`에 복사
- Linux CI: `.github/workflows/ci.yml`이 `out/sprites/`에 복사하고 JAR 안에서도 `GameResourceTest` 실행
- 실행 JAR: `build-jar.cmd` 후 `java -jar out/bunsik-tycoon.jar`; 서버는 `java -cp out/bunsik-tycoon.jar bunsik.server.ServerMain`
- 누락·손상 이미지: `Sprites.image()`가 빈 값을 반환하고 기존 Java2D 다리를 그린다. 이동 표시와 게임 입력은 계속 동작한다.

외부 이미지·코드는 사용하지 않았다. 두 PNG와 생성 코드 모두 프로젝트에서 직접 작성했으므로 별도 외부 라이선스나 출처가 없다.

## B7 상점 작업과의 겹침

B7 클라이언트 커밋 `d184277`은 `GamePanel`의 B키·이동 속도 배율·열린 테이블 상호작용, `StoreRenderer`의 열린 테이블 좌표를 수정했다. A9도 두 파일에 닿지만 게임 입력·상점 처리·`moveRate`는 유지하고, 상태를 관찰하는 화면 전용 애니메이션과 손님 그리기 부분만 추가했다. `StoreRenderer`는 계속 `StoreLayout.tablesFor(state.tables().size())`를 사용한다. B7은 이미 현재 `main`에 머지돼 있어 지금 당장 해결할 충돌은 없다. 이후 B7 관련 렌더링 수정이 추가되면 PR에서 `GamePanel`의 그리기 호출과 `StoreRenderer`의 테이블 반복문을 차민과 함께 확인해야 한다.

## 검증

- `verify-game.cmd`: 기본 빌드, 기존 화면·게임 입력 검사와 `GameResourceTest` 통과
- `build-jar.cmd` 후 JAR에서 `GameResourceTest` 통과: 프레임 로딩·이동·렌더링
- 걷기 PNG를 제외한 별도 JAR에서 `GameResourceTest --missing` 통과: 대체 다리 그림 렌더링
- 실제 두 노트북 화면, 학교 네트워크와 배포 JAR 시연은 팀 검토 때 확인 필요
