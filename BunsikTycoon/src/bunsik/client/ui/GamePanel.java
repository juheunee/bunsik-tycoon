package bunsik.client.ui;

import bunsik.common.*;
import bunsik.common.Menu;
import bunsik.client.render.StoreRenderer;
import bunsik.client.render.DowntownInterior;
import bunsik.client.render.ChefWalk;
import bunsik.client.render.Sprites;
import bunsik.client.render.CustomerWalkAnimator;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.*;

// 식당 상태를 화면에 표시하고 키보드 조작을 서버에 보낼 명령으로 바꾼다.
public final class GamePanel extends JPanel {
    private StoreSnapshot state=StoreSnapshot.empty(),opponent;
    // 같은 틱의 STORE_INFO (손님 유형, 콤보), 받기 전에는 null
    private StoreInfo info,opponentInfo;
    // 식당 위에 떠올랐다 사라지는 글자 (골드, 벌점), 식당 좌표 기준
    private record Floater(String text,Color color,int size,int x,int y,long startMs) { }
    private static final long FLOAT_MS=1100;
    private final List<Floater> floaters=new ArrayList<>();
    // 2P 만족도 비교 막대의 현재 채움 비율 0~1 (실제 만족도로 매 틱 조금씩 이동)
    private double myBar,otherBar;
    private final Set<String> pressed=new HashSet<>();
    private final Consumer<Message> sender;
    private final Timer timer;
    private final ChefWalk myWalk = new ChefWalk(), otherWalk = new ChefWalk();
    private final CustomerWalkAnimator customers = new CustomerWalkAnimator();
    private final CustomerWalkAnimator opponentCustomers = new CustomerWalkAnimator();
    private double x=state.chefX(),y=state.chefY();
    private boolean left,blocked=true,versus,hideOpponent,hDown,spaceDown,noticeBeforeState;
    private String notice="서버 시작 대기 중",nickname="사장님",otherName="상대";
    private int countdown=-1;
    private boolean paused;
    private double moveRate=1;
    private final JButton exit, opponentButton, chatToggle, help;
    private JButton sound;
    private boolean dialogOpen;
    private ChatPanel chat;
    private boolean chatCollapsed;
    private record Interaction(Menu station, int table, String hint, boolean available, boolean cook) {
        Interaction(int table, String hint, boolean available) {
            this(null, table, hint, available, false);
        }
    }
    private Interaction pending;
    // 요청을 보낸 시각, 응답이 PENDING_NOTICE_MS 넘게 없을 때만 "서버 응답 대기" 표시
    private long pendingSinceMs;
    private static final long PENDING_NOTICE_MS = 3000;
    // 손 선택 중인 요청(DISCARD 또는 SERVE), 선택 중이 아니면 null
    private MessageType choosingHand;

    // 같은 동작을 중복 요청하지 않도록 서버 응답을 기다리는 동안 추가 입력을 거른다.
    private void interact() {
        // 손 선택 중 SPACE: 취소
        if (choosingHand!=null) {
            choosingHand=null;
            repaint();
            return;
        }
        if (blocked || pending!=null) return;
        Interaction target=target();
        if (target==null || !target.available()) return;
        pending=target;
        pendingSinceMs=System.nanoTime()/1_000_000L;
        noticeBeforeState=false;
        if (target.cook()) {
            // COOK에는 메뉴만 들어가므로 서버가 조리 위치를 확인할 수 있게 MOVE를 먼저 보낸다.
            sender.accept(new Message(MessageType.MOVE,(int)x,(int)y,left));
            sender.accept(new Message(MessageType.COOK,target.station()));
        } else {
            sender.accept(new Message(MessageType.INTERACT,(int)x,(int)y));
         // 양손 모두 음식이면 서버 안내(TOAST)와 함께 버릴 손 선택 시작
            if (StoreLayout.nearKitchenTarget(StoreLayout.DISCARD,(int)x,(int)y)
                    && state.hands().stream().allMatch(hand->hand.menu()!=null)) {
                choosingHand=MessageType.DISCARD;
                pressed.clear();
            }
            // 주문 메뉴를 양손에 모두 들고 서빙하면 서빙할 손 선택 시작
            if (target.table()>=0) {
                var table=state.tables().get(target.table());
                if (table.state()==TableState.WAITING_FOOD && table.menu()!=null
                        && state.hands().stream().allMatch(hand->hand.menu()==table.menu())) {
                    choosingHand=MessageType.SERVE;
                    pressed.clear();
                }
            }
        }
    }
    
    // 방향키 왼쪽/A: 왼손, 오른쪽/D: 오른손
    private void chooseHand(String key) {
        int hand=key.equals("LEFT")||key.equals("A")?0:key.equals("RIGHT")||key.equals("D")?1:-1;
        if (hand<0) return;
        MessageType type=choosingHand;
        choosingHand=null;
        pending=new Interaction(-1,"",true);
        pendingSinceMs=System.nanoTime()/1_000_000L;
        noticeBeforeState=false;
        sender.accept(new Message(type,hand));
        repaint();
    }

    // 현재 위치와 손에 든 물건에 따라 스페이스바로 할 수 있는 동작과 안내 문구를 정한다.
    private Interaction target() {
        int currentX=(int)x, currentY=(int)y;
        if (StoreLayout.nearKitchenTarget(StoreLayout.DISH_BIN, currentX, currentY)) {
            boolean hasDish = state.hands().stream().anyMatch(StoreSnapshot.Hand::dish);
            return new Interaction(-1, hasDish ? "SPACE" : "내려놓을 그릇 없음", hasDish);
        }
        boolean hasFood = state.hands().stream().anyMatch(hand -> hand.menu() != null);
        if (StoreLayout.nearKitchenTarget(StoreLayout.DISCARD, currentX, currentY)) {
            return new Interaction(-1, hasFood ? "SPACE" : "폐기할 음식 없음", hasFood);
        }
        var station=StoreLayout.nearestStation(currentX,currentY);
        if (station!=null) {
            Menu menu=station.menu();
            Long remaining = state.stations().get(menu);
            // 조리대 안내는 SPACE 대신 메뉴명 표시 (다섯 조리대 구분용)
            if (remaining == null) return new Interaction(menu, -1, menu.label, true, true);
            if (remaining > 0) return new Interaction(menu, -1, menu.label + " 조리 중", false, false);
            boolean freeHand = state.hasFreeHand();
            return new Interaction(menu, -1, freeHand ? menu.label : "한 손을 비워 주세요", freeHand, false);
        }
        int nearest=-1;
        double best=StoreLayout.TABLE_REACH;
        // 열린 테이블(STATE로 받은 개수)만 상호작용 대상, 좌표는 테이블 수에 맞는 배치
        var positions=StoreLayout.tablesFor(state.tables().size());
        for (int i=0;i<state.tables().size();i++) {
            double distance=StoreLayout.distance(positions.get(i),currentX,currentY);
            if (distance<best) {
                nearest=i;
                best=distance;
            }
        }
        if (nearest<0) return null;
        var table=state.tables().get(nearest);
        return switch (table.state()) {
            case WAITING_ORDER -> new Interaction(nearest,"SPACE",true);
            case WAITING_FOOD -> {
                boolean matchingFood = table.menu() != null
                        && state.hands().stream().anyMatch(hand -> hand.menu() == table.menu());
                yield new Interaction(nearest, matchingFood ? "SPACE"
                        : hasFood ? "주문 메뉴가 달라요" : "음식 준비 필요", hasFood);
            }
            case DIRTY -> new Interaction(nearest,
                    state.hasFreeHand() ? "SPACE" : "한 손을 비워 주세요", state.hasFreeHand());
            case EATING -> new Interaction(nearest,"식사 중",false);
            case EMPTY -> null;
        };
    }

    public GamePanel(Consumer<Message> sender,Runnable onExit) {this(sender,onExit,()->{});}
    public GamePanel(Consumer<Message> sender,Runnable onExit,Runnable onHelp) {
        this.sender=sender;setLayout(null);setPreferredSize(new Dimension(1200,700));UiKit.style(this);setFocusable(true);
        // 한글 입력 모드에서도 WASD, B, H, P 키가 동작하도록 게임 화면의 입력기 사용 해제 (채팅 입력창은 별도 컴포넌트라 한글 입력 유지)
        enableInputMethods(false);
        exit=UiKit.button("나가기",new Color(103,69,47),onExit);add(exit);exit.setFocusable(false);
        help=UiKit.helpButton(onHelp);add(help);
        opponentButton=UiKit.button("상대 식당 숨기기",new Color(103,69,47),()-> {
            toggleOpponent();
            requestFocusInWindow();
        });
        opponentButton.setFocusable(false);
        opponentButton.setVisible(false);
        add(opponentButton);
        // 접힘: 마지막 대화 한 줄을 보여 주는 채팅 바, 펼침: 채팅창 오른쪽 위 접기 단추 (버튼 글자는 테스트와 화면 읽기용)
        chatToggle=new JButton("채팅 펼치기 ▲"){
            @Override protected void paintComponent(Graphics graphics){
                Graphics2D g=(Graphics2D)graphics.create();Sprites.quality(g);
                Color brown=new Color(103,69,47);
                int w=getWidth(),h=getHeight();
                if(chatCollapsed){
                    Sprites.rounded(g,1,1,w-3,h-3,10,new Color(255,246,228,235),brown);
                    Sprites.text(g,"채팅",10,h/2+5,12,brown);
                    if(chat!=null)chat.paintPreview(g,48,h/2+5,w-30);
                    g.setColor(brown);g.fillPolygon(new int[]{w-22,w-12,w-17},new int[]{h/2+3,h/2+3,h/2-3},3);
                }else{
                    g.setColor(brown);g.fillPolygon(new int[]{w/2-5,w/2+5,w/2},new int[]{h/2-3,h/2-3,h/2+3},3);
                }
                g.dispose();
            }
        };
        chatToggle.setContentAreaFilled(false);chatToggle.setBorderPainted(false);chatToggle.setFocusPainted(false);
        chatToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chatToggle.addActionListener(e->setChatCollapsed(!chatCollapsed));
        chatToggle.setFocusable(false);
        chatToggle.setVisible(false);
        add(chatToggle);
        bind("ESCAPE",false,onExit);
        for(String key:new String[]{"UP","DOWN","LEFT","RIGHT","W","A","S","D"}) {
            bind(key,false,()->{if(choosingHand!=null){chooseHand(key);return;}if(!blocked)pressed.add(key);});bind(key,true,()->pressed.remove(key));
        }
        bind("SPACE",false,()-> {
            if (!spaceDown) {
                spaceDown=true;
                interact();
            }
        });
        bind("SPACE",true,()->spaceDown=false);
        bind("H",false,()-> {
            if (hDown) return;
            hDown = true;
            toggleOpponent();
        });
        bind("H",true,()->hDown=false);
        addFocusListener(new FocusAdapter(){@Override public void focusLost(FocusEvent e){clearInput();}});
        // 게임 화면 클릭: 채팅 입력 중이면 입력을 끝내고 게임 조작으로 복귀
        addMouseListener(new MouseAdapter(){@Override public void mousePressed(MouseEvent e){
            if(chat!=null&&chat.isEditing())chat.leaveGameInput();else requestFocusInWindow();
        }});
        // 하트, 떠오르는 글자, 비교 막대가 계속 움직이므로 매 틱 다시 그림
        timer=new Timer(GameConfig.INPUT_TICK_MS,e->{
            tick();
            myBar+=(barTarget(state)-myBar)*0.15;
            otherBar+=(barTarget(opponent)-otherBar)*0.15;
            floaters.removeIf(f->System.currentTimeMillis()-f.startMs()>FLOAT_MS);
            repaint();
        });
    }
    public void bind(String key,boolean release,Runnable action) {
        String id=(release?"release-":"press-")+key;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke((release?"released ":"pressed ")+key),id);
        getActionMap().put(id,new AbstractAction(){public void actionPerformed(ActionEvent e){
            if (dialogOpen || (chat != null && chat.isEditing())) return;
            action.run();
        }});
    }
    /** 물음표 왼쪽 소리 설정 버튼 추가 */
    public void soundButton(Runnable onSound) {sound=UiKit.soundButton(onSound);add(sound);}
    public void setChatPanel(ChatPanel next) {
        if (chat == next) return;
        if (chat != null) remove(chat);
        chat = next;
        // 게임 중 채팅은 기본으로 접힘, Enter 또는 채팅 바로 펼침
        chatCollapsed = true;
        if (chat != null) {
            add(chat);
            chat.setTranslucent(false);
            chat.setVisible(false);
        }
        chatToggle.setVisible(chat != null);
        chatToggle.setText("채팅 펼치기 ▲");
        revalidate(); repaint();
    }
    private void setChatCollapsed(boolean collapsed) {
        if (chat == null) return;
        if (collapsed && chat.isEditing()) chat.cancel();
        chatCollapsed = collapsed;
        chat.setVisible(!collapsed);
        chatToggle.setText(collapsed ? "채팅 펼치기 ▲" : "채팅 접기 ▼");
        revalidate(); repaint();
        requestFocusInWindow();
    }
    // 채팅창에 포커스를 넘기기 전에 누르고 있던 이동 키를 해제한다.
    public void openChat() {
        if (chat == null) return;
        if (chatCollapsed) setChatCollapsed(false);
        clearInput();
        chat.beginGameInput();
    }
    // 입력 주기마다 이동한 좌표와 바라보는 방향을 MOVE로 보낸다.
    private void tick() {
        if(blocked||choosingHand!=null)return;
        int dx=(has("RIGHT","D")?1:0)-(has("LEFT","A")?1:0),dy=(has("DOWN","S")?1:0)-(has("UP","W")?1:0);
        if(dx==0&&dy==0)return;
        double step=GameConfig.PLAYER_SPEED*moveRate*GameConfig.INPUT_TICK_MS/1000.0/Math.hypot(dx,dy);
        var to=StoreLayout.move((int)x,(int)y,(int)Math.round(x+dx*step),(int)Math.round(y+dy*step));x=to.x();y=to.y();
        if(dx!=0)left=dx<0;sender.accept(new Message(MessageType.MOVE,(int)x,(int)y,left));repaint();
    }
    private boolean has(String a,String b){return pressed.contains(a)||pressed.contains(b);}
    // 서버 안내가 왔거나 손, 조리대, 대상 테이블에 변화가 생기면 다음 동작을 허용한다.
    public void setState(StoreSnapshot next) {
        if (pending != null && (noticeBeforeState || !next.hands().equals(state.hands())
                || (pending.station() != null && !state.stations().containsKey(pending.station())
                        && next.stations().containsKey(pending.station()))
                || tableChanged(next))) clearPending();
        customers.observe(next, System.nanoTime() / 1_000_000L);
        state=next;
        // 이동 중에는 화면에서 계산한 위치를 유지하고 멈추면 서버 좌표에 맞춘다.
        if (pressed.isEmpty() || blocked) {
            x=next.chefX();
            y=next.chefY();
            left=next.facingLeft();
        }
        repaint();
    }
    private boolean tableChanged(StoreSnapshot next) {
        int index=pending.table();
        return index>=0 && (next.tables().get(index).state()!=state.tables().get(index).state()
                || next.tables().get(index).menu()!=state.tables().get(index).menu());
    }
    private void clearPending(){pending=null;noticeBeforeState=false;}
    private boolean pendingTooLong(){return pending!=null&&System.nanoTime()/1_000_000L-pendingSinceMs>=PENDING_NOTICE_MS;}
    public void serverNotice(String text){if(pending!=null)noticeBeforeState=true;notice(text);}
    public StoreSnapshot state(){return state;}
    public void setInfo(StoreInfo next){info=next;}
    public void opponentInfo(StoreInfo next){opponentInfo=next;}

    /** 서버 EFFECT 중 화면에 글자로 띄우는 것 (골드 획득, 폐기 벌점), 요리사 머리 위에서 떠오름, 콤보는 상단 콤보 칸으로만 표시 */
    public void effect(EffectType type,int value){
        long now=System.currentTimeMillis();
        int fx=(int)x,fy=(int)y;
        switch(type){
            case GOLD->floaters.add(new Floater("+"+value+"G",Sprites.YELLOW,18,fx,fy-62,now));
            case PENALTY->{if(value>0)floaters.add(new Floater("-"+value+"G",new Color(235,64,52),18,fx,fy-62,now));}
            default->{ }
        }
        repaint();
    }

    // 만족도 막대 목표 비율, 떠난 손님이 없어 만족도가 없으면(-1) 빈 막대
    private static double barTarget(StoreSnapshot store){
        return store==null||store.satisfaction()<0?0:store.satisfaction()/100.0;
    }
    public void names(String mine,String other){nickname=mine;otherName=other;repaint();}
    // 상대 식당의 손님 이동은 내 식당과 별도로 계산한다.
    public void opponent(StoreSnapshot next){
        if (next == null) opponentCustomers.reset();
        else opponentCustomers.observe(next, System.nanoTime() / 1_000_000L);
        opponent=next;repaint();
    }
    StoreSnapshot opponentState(){return opponent;}
    public void setVersus(boolean value) {
        versus = value;
        opponentButton.setVisible(value);
        revalidate();
        repaint();
    }
    private void toggleOpponent() {
        if (!versus) return;
        hideOpponent = !hideOpponent;
        refreshOpponentButton();
    }
    private void refreshOpponentButton() {
        opponentButton.setText(hideOpponent ? "상대 식당 보기" : "상대 식당 숨기기");
        repaint();
    }
    public void setPaused(boolean value){paused=value;repaint();}
    public void setDialogOpen(boolean value){dialogOpen=value;clearInput();}
    // 이동 속도 강화 배율 (서버 STORE_INFO 기준, 기본 1)
    public void setMoveRate(double value){moveRate=value;}
    public void countdown(int value){countdown=value;repaint();}
    public void setBlocked(boolean value){blocked=value;pressed.clear();if(value){clearPending();choosingHand=null;}}
    // 새 게임에 이전 키 입력과 응답 대기 상태, 손님 이동이 남지 않게 한다.
    public void resetSessionInput(){
        clearInput();clearPending();hideOpponent=false;
        info=null;opponentInfo=null;floaters.clear();myBar=0;otherBar=0;
        customers.reset();opponentCustomers.reset();refreshOpponentButton();
    }
    public void clearInput(){pressed.clear();spaceDown=false;hDown=false;}
    public void notice(String text){notice=text;repaint();}
    @Override public void doLayout(){
        if (versus) {UiKit.bounds(this,exit,924,16,120,30);UiKit.bounds(this,help,688,16,36,30);if(sound!=null)UiKit.bounds(this,sound,646,16,36,30);}
        else {UiKit.bounds(this,exit,1060,64,120,26);UiKit.bounds(this,help,1008,12,40,40);if(sound!=null)UiKit.bounds(this,sound,962,12,40,40);}
        UiKit.bounds(this,opponentButton,740,16,170,30);
        // 2P 식당 그림 아래 빈 공간에 배치 (접힌 채팅 바는 펼친 채팅창의 아래쪽과 같은 높이)
        if(chatCollapsed)UiKit.bounds(this,chatToggle,890,636,300,32);
        else UiKit.bounds(this,chatToggle,1160,534,26,22);
        if (chat != null) UiKit.bounds(this,chat,890,532,300,136);
    }
    @Override public void addNotify(){super.addNotify();timer.start();}
    @Override public void removeNotify(){timer.stop();clearInput();super.removeNotify();}
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);Graphics2D g=UiKit.canvas(this,graphics);
        g.setColor(new Color(44,28,18));g.fillRect(0,0,1200,700);
        for(int i=0;i<1200;i+=48){g.setColor(new Color(51,32,20));g.drawLine(i,92,i,670);}
        g.setColor(Sprites.RED);g.fillRect(0,0,1200,60);
        Sprites.text(g,"도전! 분식왕",28,40,25,new Color(137,34,19));Sprites.text(g,"도전! 분식왕",27,37,24,Sprites.YELLOW);
        String[] labels={"골드","다녀간 손님","판매 메뉴","만족도"};
        String[] values={""+state.gold(),""+state.servedCustomers(),""+state.sales(),state.satisfaction()<0?"-":state.satisfaction()+"%"};
        int[] widths={62,80,70,70};int pos=195;
        for(int i=0;i<4;i++){Sprites.rounded(g,pos,10,widths[i],44,7,UiKit.CREAM,null);Sprites.center(g,labels[i],pos+widths[i]/2,25,11,new Color(133,87,52));Sprites.center(g,values[i],pos+widths[i]/2,49,22,new Color(180,39,26));pos+=widths[i]+9;}
        // 콤보 칸: 2콤보부터 표시, 끊기면(0) 사라짐
        if(info!=null&&info.combo()>=2){
            Sprites.rounded(g,516,10,76,44,7,new Color(255,236,160),new Color(214,160,20));
            Sprites.center(g,"콤보",554,25,11,new Color(133,87,52));
            Sprites.center(g,"x"+info.combo(),555,51,22,new Color(120,24,14));Sprites.center(g,"x"+info.combo(),554,49,22,Sprites.RED);
        }
        Sprites.rounded(g,1058,9,128,44,7,new Color(57,26,12),null);Sprites.text(g,"남은 시간",1068,25,10,UiKit.CREAM);
        long seconds=(state.timeLeftMs()+999)/1000;Sprites.center(g,String.format("%d:%02d",seconds/60,seconds%60),1122,45,24,Sprites.YELLOW);
        g.setColor(new Color(63,38,22));g.fillRect(0,60,1200,32);
        Sprites.text(g,nickname+"의 식당",14,82,14,Sprites.YELLOW);
        // 2P에서 상대 식당을 펼쳤을 때만 화면을 둘로 나눈다.
        boolean split = versus && !hideOpponent;
        Interaction target=blocked?null:target();
        String hint=choosingHand!=null?"← "+state.hands().get(0).label()+", → "+state.hands().get(1).label()
                :pendingTooLong()?"서버 응답 대기":target==null?"":target.hint();
        long nowMs = System.nanoTime() / 1_000_000L;
        // 내 식당에만 선 조리대 강조, 손 선택이나 입력 차단 중에는 없음
        var selected = blocked || choosingHand != null ? null : KitchenOverlay.selectedStation(state, (int) x, (int) y);
        if (versus) {
            drawVersusBar(g);
            // 상대 식당 이름은 비교 막대 오른쪽, 화면 오른쪽 끝에 맞춤 (상대 식당을 숨겨도 막대 주인 구분용으로 표시)
            String otherStore=otherName+"의 식당";
            g.setFont(Sprites.font(14,Font.BOLD));
            Sprites.text(g,otherStore,1186-g.getFontMetrics().stringWidth(otherStore),82,14,Sprites.YELLOW);
        }
        if (split) {
            drawVersusStore(g,state,info,floaters,10,92,580,435,(int)x,(int)y,left,hint,selected,customers,nowMs);
            if (opponent == null) {
                Sprites.center(g,"상대 식당 상태를 기다리는 중",900,400,18,UiKit.CREAM);
            } else {
                drawVersusStore(g,opponent,opponentInfo,List.of(),610,92,580,435,opponent.chefX(),opponent.chefY(),opponent.facingLeft(),"",null,opponentCustomers,nowMs);
            }
            g.setColor(new Color(19,12,8));g.fillRect(598,92,4,578);
        } else if (versus) {
            drawVersusStore(g,state,info,floaters,10,92,1180,578,(int)x,(int)y,left,hint,selected,customers,nowMs);
        } else drawStore(g,state,info,floaters,130,98,940,566,(int)x,(int)y,left,hint,selected,customers,nowMs);
        // 서버 PAUSE 상태 표시 (서버 안내 문구는 정지 화면 위에 보이도록 먼저 그림)
        if(paused){g.setColor(new Color(0,0,0,120));g.fillRect(0,92,1200,578);Sprites.center(g,versus?"잠시 멈춤":"일시 정지 (P: 계속)",600,400,40,Color.WHITE);}
        if(!notice.isEmpty()){
            int noticeY=split?540:98;
            Sprites.rounded(g,360,noticeY,480,26,20,new Color(54,34,18,230),null);
            Sprites.center(g,notice,600,noticeY+18,12,Sprites.YELLOW);
        }
        if(countdown>0){g.setColor(new Color(0,0,0,145));g.fillRect(0,92,1200,578);Sprites.center(g,""+countdown,600,422,135,Sprites.RED);Sprites.center(g,""+countdown,600,416,125,Sprites.YELLOW);}
        g.dispose();
    }
    /** 식당 이름 줄의 만족도 비교: 가운데 VS 양옆으로 각자 만족도만큼 바깥쪽으로 차는 막대(내 쪽 빨강, 상대 청록), 앞선 쪽 끝에 왕관 */
    private void drawVersusBar(Graphics2D g){
        int cx=600,by=67,bw=270,bh=18;
        int mine=state.satisfaction(),other=opponent==null?-1:opponent.satisfaction();
        satisfactionBar(g,cx-30-bw,by,bw,bh,myBar,mine,Sprites.RED,new Color(246,120,90),true);
        satisfactionBar(g,cx+30,by,bw,bh,otherBar,other,new Color(70,150,176),new Color(140,205,220),false);
        Sprites.rounded(g,cx-24,by-6,48,30,6,Sprites.INK,null);
        Sprites.rounded(g,cx-22,by-4,44,26,5,Sprites.YELLOW,null);
        Sprites.center(g,"VS",cx,by+15,15,Sprites.RED);
        if(mine>=0&&other>=0&&mine!=other)
            Sprites.pixelArt(g,Sprites.CROWN,mine>other?cx-30-bw-28:cx+30+bw+7,by-1,3,false);
    }
    /** 비교 막대 한쪽: 가운데(VS 쪽)에서 바깥으로 차고, 바깥 끝에 만족도 숫자 */
    private static void satisfactionBar(Graphics2D g,int x,int y,int w,int h,double ratio,int value,Color fill,Color light,boolean left){
        g.setColor(Sprites.INK);g.fillRect(x-3,y-3,w+6,h+6);
        g.setColor(new Color(96,62,40));g.fillRect(x,y,w,h);
        int fw=(int)Math.round(w*Math.max(0,Math.min(1,ratio))),fx=left?x+w-fw:x;
        g.setColor(fill);g.fillRect(fx,y,fw,h);
        g.setColor(light);g.fillRect(fx,y,fw,4);
        String text=value<0?"-":value+"%";
        g.setFont(Sprites.font(12,Font.BOLD));
        Sprites.text(g,text,left?x+6:x+w-6-g.getFontMetrics().stringWidth(text),y+14,12,UiKit.CREAM);
    }
    private void drawVersusStore(Graphics2D g,StoreSnapshot snapshot,StoreInfo storeInfo,List<Floater> floats,int bx,int by,int w,int h,
                                 int chefX,int chefY,boolean facingLeft,String hint,StoreLayout.CookStation selected,
                                 CustomerWalkAnimator animator,long nowMs) {
        double canvasX = getWidth()/1200.0;
        double canvasY = getHeight()/700.0;
        double scale = Math.min(w*canvasX/StoreLayout.WIDTH,h*canvasY/StoreLayout.HEIGHT);
        double width = scale*StoreLayout.WIDTH/canvasX;
        double height = scale*StoreLayout.HEIGHT/canvasY;
        drawStore(g,snapshot,storeInfo,floats,bx+(w-width)/2,by+(h-height)/2,width,height,chefX,chefY,facingLeft,hint,selected,animator,nowMs);
    }
    private void drawStore(Graphics2D g,StoreSnapshot state,StoreInfo info,List<Floater> floats,double bx,double by,double w,double h,
                                  int x,int y,boolean left,String hint,StoreLayout.CookStation selected,
                                  CustomerWalkAnimator animator,long nowMs){
        Graphics2D room=(Graphics2D)g.create();
        room.translate(bx,by);
        room.scale(w/StoreLayout.WIDTH,h/StoreLayout.HEIGHT);
        room.clipRect(0,0,StoreLayout.WIDTH,StoreLayout.HEIGHT);
        var interior = versus ? null : DowntownInterior.PREVIEW;
        ChefWalk walk = animator == opponentCustomers ? otherWalk : myWalk;
        walk.observe(x,y,nowMs);
        StoreRenderer.paint(room,state,x,y,left,g2->KitchenOverlay.paint(g2,state,interior,selected),hint,animator,nowMs,interior,walk,info);
        long now=System.currentTimeMillis();
        for(Floater f:floats){
            double t=Math.min(1,(now-f.startMs())/(double)FLOAT_MS);
            int alpha=(int)Math.round(255*(t<0.6?1:(1-t)/0.4));
            int fy=f.y()-(int)Math.round(28*t);
            Color shade=new Color(90,40,10,alpha),color=new Color(f.color().getRed(),f.color().getGreen(),f.color().getBlue(),alpha);
            for(int[] d:new int[][]{{-1,0},{1,0},{0,-1},{0,1},{1,1}})Sprites.center(room,f.text(),f.x()+d[0],fy+d[1],f.size(),shade);
            Sprites.center(room,f.text(),f.x(),fy,f.size(),color);
        }
        room.dispose();
    }
}
