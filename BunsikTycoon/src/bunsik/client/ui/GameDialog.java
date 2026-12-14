package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.common.DifficultyConfig;
import bunsik.common.GameConfig;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

/** 게임 화면과 같은 색과 글꼴을 쓰는 입력 차단 안내창. */
final class GameDialog extends JDialog {
    private boolean exitSelected;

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
                }
                g.dispose();
            }
        };
        content.setPreferredSize(new Dimension(560,exitConfirm?260:515));
        setContentPane(content);
        if (exitConfirm) {
            JButton leave=UiKit.button("나가기",new Color(122,83,56),()->{exitSelected=true;dispose();});
            JButton keep=UiKit.button("계속하기",Sprites.RED,this::dispose);
            leave.setBounds(72,195,188,46);keep.setBounds(300,195,188,46);
            content.add(leave);content.add(keep);
            getRootPane().setDefaultButton(keep);
            key("ENTER",this::dispose);
        } else {
            String[] lines={
                    "이동  방향키 / WASD     상호작용  SPACE",
                    "상점  B     나가기 확인  ESC",
                    "1P  일시정지 / 계속  P",
                    "2P  상대 식당 보기 / 숨기기  H     채팅  Enter"
            };
            int y=94;
            for(String line:lines){
                JLabel label=new JLabel(line,SwingConstants.CENTER);
                UiKit.style(label);label.setFont(Sprites.font(17,Font.PLAIN));
                label.setBounds(24,y,512,37);content.add(label);y+=43;
            }
            // 게임 규칙: 손님 유형, 콤보, 폐기 벌점, 별점 (수치는 설정값에서 가져옴)
            int[] star=GameConfig.STAR_SATISFACTION;
            String[] rules={
                    "왕관 VIP 손님  가격 "+DifficultyConfig.VIP_PRICE_MULTIPLIER+"배, 오래 못 기다려요",
                    "찻잔 느긋한 손님  오래 기다리지만 팁은 절반",
                    "콤보  "+GameConfig.COMBO_WINDOW_MS/1000+"초 안에 연속 서빙하면 팁 +"+Math.round(GameConfig.COMBO_TIP_STEP*100)
                            +"%씩 (최대 +"+Math.round(GameConfig.COMBO_TIP_MAX*100)+"%)",
                    "폐기  음식을 버리면 메뉴 가격의 "+Math.round(GameConfig.DISCARD_PENALTY_RATE*100)+"% 골드 차감",
                    "별점  만족도 "+star[0]+"%, "+star[1]+"%, "+star[2]+"% 이상이면 별 1, 2, 3개"
            };
            y+=8;
            for(String line:rules){
                JLabel label=new JLabel(line,SwingConstants.CENTER);
                UiKit.style(label);label.setFont(Sprites.font(14,Font.PLAIN));
                label.setBounds(24,y,512,28);content.add(label);y+=31;
            }
            JButton close=UiKit.button("닫기",Sprites.RED,this::dispose);
            close.setBounds(192,y+14,176,48);content.add(close);
            getRootPane().setDefaultButton(close);
            key("ENTER",this::dispose);
        }
        key("ESCAPE",this::dispose);
        pack();setLocationRelativeTo(owner);
    }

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
