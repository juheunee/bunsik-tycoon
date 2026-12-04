package bunsik.client.ui;

import bunsik.client.render.Sprites;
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
        content.setPreferredSize(new Dimension(560,exitConfirm?260:410));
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
                    "영업  주문 → 조리 → 서빙 → 그릇 정리",
                    "손님  대기줄 · 테이블 · 인내심",
                    "상점  B     일시정지  P (1P)",
                    "2P  H 상대 식당 · Enter 채팅"
            };
            int y=94;
            for(String line:lines){
                JLabel label=new JLabel(line,SwingConstants.CENTER);
                UiKit.style(label);label.setFont(Sprites.font(17,Font.PLAIN));
                label.setBounds(24,y,512,37);content.add(label);y+=43;
            }
            JButton close=UiKit.button("닫기",Sprites.RED,this::dispose);
            close.setBounds(192,332,176,48);content.add(close);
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
