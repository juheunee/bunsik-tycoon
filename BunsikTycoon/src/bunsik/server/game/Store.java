package bunsik.server.game;

import bunsik.common.CustomerType;
import bunsik.common.DifficultyConfig;
import bunsik.common.EffectType;
import bunsik.common.GameConfig;
import bunsik.common.Menu;
import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.StoreInfo;
import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot;
import bunsik.common.StoreSnapshot.Hand;
import bunsik.common.TableState;
import bunsik.common.UpgradeType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

/** 게임 규칙 (GameRoom 게임 루프 스레드 전용) */
public final class Store {

    private final CustomerSchedule schedule;
    private final Chef chef = new Chef();
    // An absent station is idle. A zero deadline means the food is ready to pick up.
    private final EnumMap<Menu, Long> cookEndsAt = new EnumMap<>(Menu.class);
    private final Table[] tables = new Table[GameConfig.MAX_TABLE_COUNT];
    private final EnumMap<UpgradeType, Integer> levels = new EnumMap<>(UpgradeType.class);
    // 손님이 앉을 수 있는 테이블 수 (테이블 추가 강화마다 1개씩, 앞에서부터)
    private int openTables = GameConfig.TABLE_COUNT;
    private final Deque<Customer> queue = new ArrayDeque<>();
    private final List<Message> events = new ArrayList<>();

    private long startAt = -1;
    private long endAt = -1;
    private long nextArrivalAt;
    private int nextCustomerId = 1;

    private int gold;
    private int visited;
    private int served;
    private double satisfactionSum;
    private int satisfactionCount;
    private int angry;
    private int stage = 1;
    // 연속 서빙 수와 마지막 서빙 시각 (화난 손님 퇴장 또는 COMBO_WINDOW_MS 초과 시 0)
    private int combo;
    private long lastServeAt;

    public Store(long seed) {
        this.schedule = new CustomerSchedule(seed);
        for (int i = 0; i < tables.length; i++) {
            tables[i] = new Table();
        }
        for (UpgradeType u : UpgradeType.values()) {
            levels.put(u, 0);
        }
    }

    /** 열린 테이블만 (테이블 추가 강화 전에는 앞 4개) */
    private List<Table> open() {
        return Arrays.asList(tables).subList(0, openTables);
    }

    public void begin(long now) {
        startAt = now;
        endAt = now + GameConfig.GAME_DURATION_MS;
        nextArrivalAt = now + GameConfig.ARRIVAL_GAP_MIN_MS;
    }

    private boolean running(long now) {
        return startAt >= 0 && now < endAt;
    }

    // ===== 시간 흐름 =====

    public void update(long now) {
        if (!running(now)) {
            return;
        }
        updateStage(now);
        expireCombo(now);
        arriveCustomers(now);
        dropImpatientCustomers(now);
        seatCustomers();
        finishMeals(now);
        finishCooking(now);
    }

    /** 경과 시간 기준 단계 상승 (두 식당 공통 기준) */
    private void updateStage(long now) {
        int current = DifficultyConfig.stageAt(now - startAt);
        if (current != stage) {
            stage = current;
            toast(stage + "단계! 손님이 더 자주 오고 메뉴가 늘어나요");
            effect(EffectType.STAGE, stage);
        }
    }

    /** 마지막 서빙 후 콤보 유지 시간이 지나면 콤보 끊김 */
    private void expireCombo(long now) {
        if (combo > 0 && now - lastServeAt > GameConfig.COMBO_WINDOW_MS) {
            combo = 0;
        }
    }

    private void arriveCustomers(long now) {
        while (now >= nextArrivalAt && nextArrivalAt < endAt) {
            // 수용 여부와 무관한 동일 순서 추첨 (두 식당 명단 일치용), 단계는 도착 예정 시각 기준
            CustomerSchedule.Draw d = schedule.next(DifficultyConfig.stageAt(nextArrivalAt - startAt));
            if (queue.size() < GameConfig.QUEUE_CAPACITY) {
                double rate = switch (d.type()) {
                    case VIP -> DifficultyConfig.VIP_PATIENCE_RATE;
                    case RELAXED -> DifficultyConfig.RELAXED_PATIENCE_RATE;
                    case NORMAL -> 1.0;
                };
                long patienceMs = Math.round(GameConfig.PATIENCE_MS * rate);
                queue.addLast(new Customer(
                        nextCustomerId++,
                        d.menu(),
                        d.look(),
                        nextArrivalAt,
                        d.type(),
                        patienceMs));
            } else {
                toast("줄이 너무 길어서 손님이 그냥 지나갔어요");
            }
            nextArrivalAt += d.gap();
        }
    }

    private void dropImpatientCustomers(long now) {
        Iterator<Customer> it = queue.iterator();
        while (it.hasNext()) {
            if (it.next().patience(now) <= 0) {
                it.remove();
                leaveAngry();
            }
        }
        for (Table t : open()) {
            boolean waiting = t.state == TableState.WAITING_ORDER || t.state == TableState.WAITING_FOOD;
            if (waiting && t.customer.patience(now) <= 0) {
                t.clear();
                leaveAngry();
            }
        }
    }

    private void leaveAngry() {
        visited++;
        angry++;
        satisfactionCount++;
        combo = 0;
        toast("손님이 기다리다 지쳐서 화를 내며 떠났어요...");
        effect(EffectType.ANGRY, 0);
    }

    private void seatCustomers() {
        for (Table t : open()) {
            if (queue.isEmpty()) {
                return;
            }
            if (t.state == TableState.EMPTY) {
                t.customer = queue.pollFirst();
                t.state = TableState.WAITING_ORDER;
            }
        }
    }

    private void finishMeals(long now) {
        for (Table t : open()) {
            if (t.state == TableState.EATING && now >= t.customer.eatEndAt) {
                Customer c = t.customer;
                t.gold = mealGold(c);
                t.customer = null;
                t.state = TableState.DIRTY;
                visited++;
            }
        }
    }

    /** 식사 값: 가격(VIP 2배) + 팁(인내심 비례, 느긋한 손님 절반, 서빙 당시 콤보만큼 추가) */
    static int mealGold(Customer c) {
        int price = c.menu.price * (c.type == CustomerType.VIP ? DifficultyConfig.VIP_PRICE_MULTIPLIER : 1);
        double tipRate = c.type == CustomerType.RELAXED ? DifficultyConfig.RELAXED_TIP_RATE : 1.0;
        double comboBonus = Math.min(GameConfig.COMBO_TIP_MAX, GameConfig.COMBO_TIP_STEP * Math.max(0, c.comboAtServe - 1));
        return price + (int) Math.round(price * GameConfig.TIP_RATE * c.patienceAtServe * tipRate * (1 + comboBonus));
    }

    private void finishCooking(long now) {
        for (var station : cookEndsAt.entrySet()) {
            if (station.getValue() != 0 && now >= station.getValue()) {
                station.setValue(0L);
                events.add(new Message(MessageType.COOK_DONE, station.getKey()));
            }
        }
    }

    // ===== 플레이어 행동 =====

    /** 행동 메시지 처리 (값 오류 시 IllegalArgumentException) */
    public void handle(Message m, long now) {
        switch (m.type()) {
            case MOVE -> onMove(m.getInt(0), m.getInt(1), m.getBool(2));
            case INTERACT -> onInteract(m.getInt(0), m.getInt(1), now);
            case COOK -> onCook(Menu.valueOf(m.get(0)), now);
            case DISCARD -> onDiscard(m.getInt(0), now);
            case SERVE -> onServe(m.getInt(0), now);
            case BUY -> onBuy(UpgradeType.valueOf(m.get(0)), now);
            default -> {
            }
        }
    }

    private void onMove(int x, int y, boolean facingLeft) {
        chef.x = StoreLayout.clampX(x);
        chef.y = StoreLayout.clampY(y);
        chef.facingLeft = facingLeft;
    }

    private void onInteract(int x, int y, long now) {
        if (!running(now)) {
            return;
        }
        onMove(x, y, chef.facingLeft);

        // 인내심 0 손님 먼저 퇴장 (같은 틱의 update보다 행동이 먼저 처리되므로)
        dropImpatientCustomers(now);
        
        if (StoreLayout.nearKitchenTarget(StoreLayout.DISH_BIN, chef.x, chef.y)) {
            unloadDishes();
            return;
        }
        if (StoreLayout.nearKitchenTarget(StoreLayout.DISCARD, chef.x, chef.y)) {
            discardFood();
            return;
        }
        var station = StoreLayout.nearestStation(chef.x, chef.y);
        if (station != null) {
            pickUpFood(station.menu());
            return;
        }
        int index = nearestTable(chef.x, chef.y);
        if (index < 0) {
            return;
        }
        Table t = tables[index];
        int no = index + 1;
        switch (t.state) {
            case WAITING_ORDER -> {
                t.state = TableState.WAITING_FOOD;
                toast(no + "번 테이블 주문: " + t.customer.menu.label);
                effect(EffectType.ORDER, no);
            }
            case WAITING_FOOD -> serve(t, no, now);
            case EATING -> toast("맛있게 먹는 중이에요");
            case DIRTY -> {
                int hand = chef.freeHand();
                if (hand < 0) {
                    toast("그릇을 들려면 한 손을 비워 주세요.");
                    return;
                }
                chef.hands[hand] = Hand.DISH;
                gold += t.gold;
                effect(EffectType.GOLD, t.gold);
                t.clear();
                seatCustomers();
            }
            case EMPTY -> {
            }
        }
    }

    private void pickUpFood(Menu menu) {
        if (cookEndsAt.getOrDefault(menu, -1L) != 0) return;
        int hand = chef.freeHand();
        if (hand < 0) {
            toast("음식을 들려면 한 손을 비워 주세요.");
            return;
        }
        chef.hands[hand] = new Hand(menu, false);
        cookEndsAt.remove(menu);
        toast(menu.label + "을(를) 집었어요.");
    }

    private void unloadDishes() {
        int count = 0;
        for (int i = 0; i < chef.hands.length; i++) {
            if (chef.hands[i].dish()) {
                chef.hands[i] = Hand.EMPTY;
                count++;
            }
        }
        if (count > 0) toast("설거지통에 그릇 " + count + "개를 넣었어요.");
    }

    /** 폐기 위치 INTERACT: 음식이 한 손에만 있으면 바로 폐기, 양손이면 손 선택 요청 */
    private void discardFood() {
        int foodHand = -1;
        int foodCount = 0;
        for (int i = 0; i < chef.hands.length; i++) {
            if (chef.hands[i].menu() != null) {
                foodHand = i;
                foodCount++;
            }
        }
        if (foodCount == 0) {
            toast("버릴 음식이 없어요.");
        } else if (foodCount == 1) {
            discardHand(foodHand);
        } else {
            toast("양손에 음식이 있어요. 버릴 손을 골라 주세요.");
        }
    }

    /** DISCARD|손(0 왼손, 1 오른손): 고른 손의 음식 폐기 */
    private void onDiscard(int hand, long now) {
        if (hand < 0 || hand >= chef.hands.length) {
            throw new IllegalArgumentException("Invalid hand: " + hand);
        }
        if (!running(now)) {
            return;
        }
        if (!StoreLayout.nearKitchenTarget(StoreLayout.DISCARD, chef.x, chef.y)) {
            toast("폐기 위치에서만 버릴 수 있어요.");
        } else if (chef.hands[hand].menu() == null) {
            toast("그 손에는 버릴 음식이 없어요.");
        } else {
            discardHand(hand);
        }
    }

    private void discardHand(int hand) {
        Menu menu = chef.hands[hand].menu();
        chef.hands[hand] = Hand.EMPTY;
        // 벌점은 가지고 있는 골드까지만 차감 (0 아래로 내려가지 않음)
        int penalty = Math.min(gold, (int) Math.round(menu.price * GameConfig.DISCARD_PENALTY_RATE));
        gold -= penalty;
        toast((hand == 0 ? "왼손" : "오른손") + "의 " + menu.label + "을(를) 버렸어요.");
        effect(EffectType.PENALTY, penalty);
    }

    /** 테이블 INTERACT 서빙: 주문 메뉴가 한 손에만 있으면 바로 서빙, 양손 모두면 손 선택 요청 */
    private void serve(Table t, int no, long now) {
        Menu ordered = t.customer.menu;
        int hand = chef.handHolding(ordered);
        if (hand < 0) {
            toast("주문 메뉴가 달라요 (주문: " + ordered.label + ")");
            return;
        }
        if (chef.hands[1 - hand].menu() == ordered) {
            toast("양손에 같은 음식이 있어요. 서빙할 손을 골라 주세요.");
            return;
        }
        serveHand(t, no, hand, now);
    }

    /** SERVE|손(0 왼손, 1 오른손): 가까운 테이블에 고른 손의 음식 서빙 */
    private void onServe(int hand, long now) {
        if (hand < 0 || hand >= chef.hands.length) {
            throw new IllegalArgumentException("Invalid hand: " + hand);
        }
        if (!running(now)) {
            return;
        }
        int index = nearestTable(chef.x, chef.y);
        if (index < 0 || tables[index].state != TableState.WAITING_FOOD) {
            toast("음식을 기다리는 테이블 앞에서만 서빙할 수 있어요.");
        } else if (chef.hands[hand].menu() != tables[index].customer.menu) {
            toast("그 손에는 주문 메뉴가 없어요.");
        } else {
            serveHand(tables[index], index + 1, hand, now);
        }
    }

    private void serveHand(Table t, int no, int hand, long now) {
        Menu ordered = t.customer.menu;
        Customer c = t.customer;
        expireCombo(now);
        combo++;
        lastServeAt = now;
        c.comboAtServe = combo;
        c.patienceAtServe = c.patience(now);
        c.served = true;
        c.eatEndAt = now + GameConfig.EAT_MS;
        t.state = TableState.EATING;
        chef.hands[hand] = Hand.EMPTY;
        served++;
        satisfactionSum += c.patienceAtServe * 100.0;
        satisfactionCount++;
        toast(no + "번 테이블에 " + ordered.label + " 서빙 완료!");
        effect(EffectType.SERVE, no);
        if (combo >= 2) {
            effect(EffectType.COMBO, combo);
        }
    }

    private void onCook(Menu menu, long now) {
        if (!running(now) || menu == null) {
            return;
        }
        var station = StoreLayout.nearestStation(chef.x, chef.y);
        if (station == null || station.menu() != menu) {
            toast("해당 메뉴의 조리대 앞에서만 요리할 수 있어요.");
        } else if (cookEndsAt.containsKey(menu)) {
            toast("조리대에 음식이 있어요.");
        } else {
            cookEndsAt.put(menu, now + cookTimeMs(menu));
        }
    }

    /** 요리 속도 강화 반영 조리 시간 */
    private long cookTimeMs(Menu menu) {
        return Math.round(menu.cookTimeMs * UpgradeType.cookTimeRate(levels.get(UpgradeType.COOK_SPEED)));
    }

    /** BUY|강화종류: 최고 단계, 남은 테이블 자리, 골드 확인 후 골드 차감과 효과 적용 */
    private void onBuy(UpgradeType type, long now) {
        if (!running(now)) {
            return;
        }
        int level = levels.get(type);
        if (level >= type.maxLevel()) {
            toast("이미 최고 단계예요");
            return;
        }
        if (type == UpgradeType.TABLE && openTables >= tables.length) {
            toast("더 놓을 자리가 없어요");
            return;
        }
        int price = type.priceFor(level);
        if (gold < price) {
            toast("골드가 부족해요 (필요: " + price + "G)");
            return;
        }
        gold -= price;
        levels.put(type, level + 1);
        if (type == UpgradeType.TABLE) {
            openTables++;
        }
        toast(type.label + " " + (level + 1) + "단계 구매! -" + price + "G");
        effect(EffectType.BUY, price);
    }

    // ===== 결과 조회 =====

    private void toast(String text) {
        events.add(new Message(MessageType.TOAST, text));
    }

    private void effect(EffectType type, int value) {
        events.add(new Message(MessageType.EFFECT, type.name(), value));
    }

    /** 쌓인 개인 메시지 꺼내기 */
    public List<Message> drainEvents() {
        List<Message> out = new ArrayList<>(events);
        events.clear();
        return out;
    }

    /** 만족도 0~100 (떠난 손님 없으면 -1) */
    public int satisfaction() {
        if (satisfactionCount == 0) {
            return -1;
        }
        return (int) Math.round(satisfactionSum / satisfactionCount);
    }

    public int gold() {
        return gold;
    }

    public int served() {
        return served;
    }

    public int visited() {
        return visited;
    }

    public TableState tableState(int index) {
        return tables[index].state;
    }

    /** 테이블 손님의 주문 메뉴 (손님 없으면 null) */
    public Menu orderedMenu(int index) {
        Customer c = tables[index].customer;
        return c == null ? null : c.menu;
    }

    /** 테이블 손님의 남은 인내심 0~1000 (손님 없으면 -1) */
    public int tablePatience(int index, long now) {
        Customer c = tables[index].customer;
        return c == null ? -1 : (int) Math.round(c.patience(now) * 1000);
    }

    public int combo() {
        return combo;
    }

    public int stage() {
        return stage;
    }

    public int level(UpgradeType type) {
        return levels.get(type);
    }

    public int angryCount() {
        return angry;
    }

    public int queueSize() {
        return queue.size();
    }

    public int playerX() {
        return chef.x;
    }

    public int playerY() {
        return chef.y;
    }

    /** 범위 안 가장 가까운 열린 테이블 번호 (없으면 -1) */
    private int nearestTable(int x, int y) {
        int best = -1;
        double bestDist = StoreLayout.TABLE_REACH;
        List<StoreLayout.Position> positions = StoreLayout.tablesFor(openTables);
        for (int i = 0; i < openTables; i++) {
            StoreLayout.Position p = positions.get(i);
            double d = Math.hypot(x - p.x(), y - p.y());
            if (d < bestDist) {
                best = i;
                bestDist = d;
            }
        }
        return best;
    }

    public StoreSnapshot snapshot(int slot, long now) {
        long timeLeftMs = startAt < 0 ? GameConfig.GAME_DURATION_MS : Math.max(0, endAt - now);
        var stations = new EnumMap<Menu, Long>(Menu.class);
        cookEndsAt.forEach((menu, endsAt) -> stations.put(menu, endsAt == 0 ? 0
                : Math.clamp(endsAt - now, 1L, (long) menu.cookTimeMs)));

        List<StoreSnapshot.TableView> tableViews = new ArrayList<>();
        for (Table t : open()) {
            Menu menu = null;
            int patience = -1;
            int appearance = 0;
            if (t.customer != null) {
                appearance = t.customer.look;
                // 주문 접수 후에만 메뉴 공개
                if (t.state == TableState.WAITING_FOOD || t.state == TableState.EATING) {
                    menu = t.customer.menu;
                }
                if (t.state == TableState.WAITING_ORDER || t.state == TableState.WAITING_FOOD) {
                    patience = (int) Math.round(t.customer.patience(now) * 1000);
                }
            }
            tableViews.add(new StoreSnapshot.TableView(t.state, menu, patience, t.gold, appearance));
        }

        List<StoreSnapshot.CustomerView> queueViews = new ArrayList<>();
        for (Customer c : queue) {
            queueViews.add(new StoreSnapshot.CustomerView((int) Math.round(c.patience(now) * 1000), c.look));
        }

        // STATE 순서: 다녀간 손님(visited) → 판매 수(served)
        return new StoreSnapshot(slot, timeLeftMs, gold, visited, served, satisfaction(),
                chef.x, chef.y, chef.facingLeft, List.of(chef.hands), stations,
                tableViews, queueViews);
    }

    /** 단계, 손님 유형, 강화 단계, 콤보 (STORE_INFO) */
    public StoreInfo storeInfo(int slot) {
        List<CustomerType> tableTypes = new ArrayList<>();
        for (Table t : open()) {
            tableTypes.add(t.customer == null ? CustomerType.NORMAL : t.customer.type);
        }
        List<CustomerType> queueTypes = new ArrayList<>();
        for (Customer c : queue) {
            queueTypes.add(c.type);
        }
        return new StoreInfo(
                slot,
                stage,
                tableTypes,
                queueTypes,
                levels.get(UpgradeType.MOVE_SPEED),
                levels.get(UpgradeType.COOK_SPEED),
                levels.get(UpgradeType.TABLE),
                combo);
    }
}
