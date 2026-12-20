package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.common.DifficultyConfig;
import bunsik.common.GameConfig;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

/** 도움말과 나가기 확인에 쓰는 모달 창이다. 창이 열린 동안 게임 조작을 막는다. */
final class GameDialog extends JDialog {
    private boolean exitSelected;
    // 도움말 탭: false 조작, true 손님과 점수
    private boolean rulesTab;
    private static final Color SUB=new Color(133,87,52), ROW=new Color(250,240,220);

    // 조작 탭: 키(| 로 여러 개) → 동작
    private static final String[][] CONTROLS={{"방향키|WASD","이동"},{"SPACE","주문 받기, 집기, 서빙, 치우기"},{"B","골드 상점 열기, 닫기"},{"1|2|3","상점이 열려 있을 때 강화"},
            {"P","일시정지 (1P)"},{"H","상대 식당 보기 (2P)"},{"Enter","채팅 (2P)"},{"ESC","나가기"}};

    // 손님과 점수 탭: 그림, 이름, 설명 (수치는 설정값에서 가져옴)
    private static String[][] rules() {
        int[] star=GameConfig.STAR_SATISFACTION;
        return new String[][]{
                {"crown","VIP 손님","가격 "+DifficultyConfig.VIP_PRICE_MULTIPLIER+"배, 인내심 짧음"},
                {"cup","느긋한 손님","인내심 "+DifficultyConfig.RELAXED_PATIENCE_RATE+"배, 팁 절반"},
                {"combo","콤보",GameConfig.COMBO_WINDOW_MS/1000+"초 안 연속 서빙, 팁 최대 +"+Math.round(GameConfig.COMBO_TIP_MAX*100)+"%"},
                {"trash","폐기","메뉴 가격의 "+Math.round(GameConfig.DISCARD_PENALTY_RATE*100)+"% 골드 차감"},
                {"star","별점","만족도 "+star[0]+"%, "+star[1]+"%, "+star[2]+"% 이상: 별 1, 2, 3개"},
                {"trophy","2P 승패","만족도, 같으면 판매 수"}};
    }

    private void paintHelp(Graphics2D g) {
        if (!rulesTab) {
            for(int i=0;i<CONTROLS.length;i++){
                int y=130+i*46;
                Sprites.rounded(g,36,y,488,42,10,i%2==0?Color.WHITE:ROW,null);
                int x=50;
                for(String k:CONTROLS[i][0].split("\\|"))x=keyCap(g,k,x,y+9);
                Sprites.text(g,CONTROLS[i][1],200,y+27,15,UiKit.INK);
            }
            return;
        }
        String[][] rules=rules();
        for(int i=0;i<rules.length;i++){
            int y=130+i*60;
            Sprites.rounded(g,36,y,488,52,10,i%2==0?Color.WHITE:ROW,null);
            icon(g,rules[i][0],52,y+10);
            Sprites.text(g,rules[i][1],100,y+22,15,UiKit.INK);
            Sprites.text(g,rules[i][2],100,y+42,13,SUB);
        }
    }

    // 흰 키 모양 상자, 다음 키를 그릴 x 반환
    private static int keyCap(Graphics2D g,String key,int x,int y) {
        g.setFont(Sprites.font(12,Font.BOLD));
        int w=Math.max(28,g.getFontMetrics().stringWidth(key)+16);
        Sprites.rounded(g,x,y+3,w,24,6,new Color(173,140,100),null);
        Sprites.rounded(g,x,y,w,24,6,Color.WHITE,new Color(122,83,56));
        Sprites.center(g,key,x+w/2,y+17,12,UiKit.INK);
        return x+w+6;
    }

    // 게임 화면과 같은 그림 (32x32 칸)
    private static void icon(Graphics2D g,String kind,int x,int y) {
        switch(kind){
            case "crown"->Sprites.pixelArt(g,Sprites.CROWN,x+5,y+5,3,false);
            case "cup"->Sprites.pixelArt(g,Sprites.CUP,x+3,y+2,3,false);
            case "trophy"->Sprites.pixelArt(g,Sprites.TROPHY,x,y,3,false);
            case "star"->Sprites.pixelArt(g,Sprites.STAR,x+2,y+3,3,false);
            case "combo"->{Sprites.rounded(g,x,y+4,32,24,6,new Color(255,236,160),new Color(214,160,20));Sprites.center(g,"x2",x+16,y+22,13,Sprites.RED);}
            case "trash"->Sprites.image("/sprites/trash-pixel.png").ifPresent(art->g.drawImage(art,x+5,y,22,27,null));
            default->{ }
        }
    }

    private GameDialog(Window owner, String title, boolean exitConfirm) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        JPanel content = new JPanel(null) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g=(Graphics2D)graphics.create();
                Sprites.quality(g);
                g.setColor(new Color(75,43,27));g.fillRect(0,0,getWidth(),getHeight());
                Sprites.rounded(g,8,8,getWidth()-16,getHeight()-16,12,UiKit.CREAM,Sprites.RED);
                Sprites.center(g,title,getWidth()/2,61,30,Sprites.RED);
                if (exitConfirm) {
                    Sprites.center(g,"게임에서 나갈까요?",getWidth()/2,130,19,UiKit.INK);
                    Sprites.center(g,"진행 중인 영업을 종료합니다.",getWidth()/2,164,14,new Color(122,83,56));
                } else {
                    paintHelp(g);
                }
                g.dispose();
            }
        };
        content.setPreferredSize(new Dimension(560,exitConfirm?260:570));
        setContentPane(content);
        if (exitConfirm) {
            JButton leave=UiKit.button("나가기",new Color(122,83,56),()->{exitSelected=true;dispose();});
            JButton keep=UiKit.button("계속하기",Sprites.RED,this::dispose);
            leave.setBounds(72,195,188,46);keep.setBounds(300,195,188,46);
            content.add(leave);content.add(keep);
            getRootPane().setDefaultButton(keep);
            key("ENTER",this::dispose);
        } else {
            JButton controls=UiKit.tabButton("조작",()->!rulesTab,()->{rulesTab=false;content.repaint();});
            JButton rules=UiKit.tabButton("손님과 점수",()->rulesTab,()->{rulesTab=true;content.repaint();});
            controls.setBounds(130,82,146,32);rules.setBounds(286,82,146,32);
            content.add(controls);content.add(rules);
            JButton close=UiKit.button("닫기",Sprites.RED,this::dispose);
            close.setBounds(200,504,160,46);content.add(close);
            getRootPane().setDefaultButton(close);
            key("ENTER",this::dispose);
        }
        key("ESCAPE",this::dispose);
        pack();setLocationRelativeTo(owner);
    }

    // 창 안에서 어느 버튼에 포커스가 있어도 단축키가 동작하도록 등록한다.
    private void key(String stroke,Runnable action) {
        String name="dialog-"+stroke;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(stroke),name);
        getRootPane().getActionMap().put(name,new AbstractAction(){
            @Override public void actionPerformed(ActionEvent event){action.run();}
        });
    }

    static GameDialog help(Window owner) {return new GameDialog(owner,"도움말",false);}
    static GameDialog exit(Window owner) {return new GameDialog(owner,"게임 나가기",true);}
    boolean exitSelected() {return exitSelected;}
}
