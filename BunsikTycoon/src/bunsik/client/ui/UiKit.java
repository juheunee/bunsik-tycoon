package bunsik.client.ui;

import bunsik.client.SoundPlayer;
import bunsik.client.render.Sprites;
import bunsik.common.Menu;
import java.awt.*;
import javax.swing.*;

// 여러 화면에서 쓰는 배경과 버튼의 모양을 통일한다.
public final class UiKit {
    private UiKit() { }
    public static final Color CREAM=new Color(255,246,228), INK=Sprites.INK, ORANGE=new Color(249,140,26);
    static {
        Font font = Sprites.font(15, Font.PLAIN);
        for (String key : new String[]{"Button.font", "Label.font", "TextField.font", "TextArea.font",
                "TextPane.font", "TitledBorder.font", "Menu.font", "MenuItem.font"}) {
            UIManager.put(key, font);
        }
    }
    public static void style(JComponent c) { c.setFont(Sprites.font(15,Font.PLAIN));c.setForeground(INK);c.setBackground(CREAM); }
    public static Graphics2D canvas(JComponent c,Graphics graphics) {
        Graphics2D g=(Graphics2D)graphics.create();Sprites.quality(g);g.scale(c.getWidth()/1200.0,c.getHeight()/700.0);return g;
    }
    public static void backdrop(Graphics2D g) {
        Sprites.background(g,1200,700);Sprites.awning(g,1200,74);
        g.setColor(new Color(226,232,234));g.fillRect(0,608,1200,26);
        g.setColor(new Color(169,184,192));g.fillRect(0,634,1200,66);
        int i=0;for(Menu menu:Menu.values())Sprites.menuIllustration(g,menu,200+(i++)*200,678,130);
    }
    public static JButton button(String text,Color color,Runnable action) {
        JButton b=new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g=(Graphics2D)graphics.create();Sprites.quality(g);
                Sprites.rounded(g,1,5,getWidth()-3,getHeight()-7,40,color.darker(),null);
                Sprites.rounded(g,1,1,getWidth()-3,getHeight()-8,40,isEnabled()?(getModel().isRollover()?color.brighter():color):new Color(180,166,143),color.darker());
                Sprites.center(g,getText(),getWidth()/2,getHeight()/2+5,Math.max(12,getHeight()/3),Color.WHITE);g.dispose();
            }
        };
        b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->{SoundPlayer.play(SoundPlayer.Sfx.BUTTON);action.run();});return b;
    }
    public static JButton helpButton(Runnable action) {
        String[] glyph={"01110","10001","00001","00110","00100","00000","00100"};
        return squareButton("?","도움말",action,(g,box)->{
            int pixel=Math.max(2,(box.width-12)/7);
            pixels(g,glyph,box.x+box.width/2-pixel*5/2,box.y+box.height/2-pixel*7/2,pixel);
        });
    }

    /** 화살표 없는 얇은 갈색 스크롤바 (채팅창, 기록 창 공통) */
    public static void thinScrollBar(JScrollBar bar) {
        Color thumb=new Color(103,69,47), track=new Color(173,159,137,90);
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(8,0));
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int orientation) {return hiddenButton();}
            @Override protected JButton createIncreaseButton(int orientation) {return hiddenButton();}
            @Override protected void paintTrack(Graphics g,JComponent c,Rectangle r) {
                g.setColor(track);
                g.fillRoundRect(r.x+2,r.y,4,r.height,4,4);
            }
            @Override protected void paintThumb(Graphics g,JComponent c,Rectangle r) {
                if (r.isEmpty()) return;
                g.setColor(thumb);
                g.fillRoundRect(r.x,r.y,8,r.height,8,8);
            }
        });
    }

    private static JButton hiddenButton() {
        JButton button=new JButton();
        button.setPreferredSize(new Dimension(0,0));
        return button;
    }

    /** 창 안의 탭 버튼: 고른 탭은 빨간 바탕에 흰 글자, 나머지는 연한 바탕 */
    public static JButton tabButton(String text,java.util.function.BooleanSupplier selected,Runnable action) {
        JButton b=new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g=(Graphics2D)graphics.create();Sprites.quality(g);
                boolean on=selected.getAsBoolean();
                Sprites.rounded(g,1,1,getWidth()-3,getHeight()-3,12,on?Sprites.RED:new Color(230,215,190),Sprites.INK);
                Sprites.center(g,getText(),getWidth()/2,getHeight()/2+5,14,on?Color.WHITE:Sprites.INK);
                g.dispose();
            }
        };
        b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e->{SoundPlayer.play(SoundPlayer.Sfx.BUTTON);action.run();});
        return b;
    }

    /** 소리 설정 버튼: 스피커와 소리 물결, 배경 음악과 효과음이 모두 꺼지면 물결 대신 X */
    public static JButton soundButton(Runnable action) {
        String[] speaker={"000011","000111","111111","111111","111111","111111","000111","000011"};
        return squareButton("소리","소리 설정",action,(g,box)->{
            int pixel=Math.max(2,(box.width-12)/10);
            int left=box.x+box.width/2-pixel*5,top=box.y+box.height/2-pixel*4;
            pixels(g,speaker,left,top,pixel);
            boolean off=(SoundPlayer.bgmMuted()||SoundPlayer.bgmVolume()==0)&&(SoundPlayer.sfxMuted()||SoundPlayer.sfxVolume()==0);
            int wx=left+pixel*7;
            if(off){
                pixels(g,new String[]{"101","010","101"},wx,top+pixel*5/2,pixel);
            }else{
                g.fillRect(wx,top+pixel*3,pixel,pixel*2);
                g.fillRect(wx+pixel*2,top+pixel,pixel,pixel*6);
            }
        });
    }

    /** 기록 버튼: 트로피 */
    public static JButton recordButton(Runnable action) {
        String[] trophy={"1111111","1011101","1011101","0111110","0011100","0001000","0011100","0111110"};
        return squareButton("기록","영업 기록",action,(g,box)->{
            int pixel=Math.max(2,(box.width-12)/8);
            pixels(g,trophy,box.x+box.width/2-pixel*7/2,box.y+box.height/2-pixel*4,pixel);
        });
    }

    // 노란 정사각형 픽셀 버튼 (빨간 상단 바, 차양 위에서도 눈에 띄도록 노란 바탕에 갈색 그림, 마우스를 올리면 연한 노랑)
    private static JButton squareButton(String text,String name,Runnable action,
            java.util.function.BiConsumer<Graphics2D,Rectangle> glyph) {
        JButton button=new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g=(Graphics2D)graphics.create();
                int side=Math.min(getWidth(),getHeight())-2;
                int x=(getWidth()-side)/2,y=(getHeight()-side)/2;
                g.setColor(ICON_BROWN);g.fillRect(x,y,side,side);
                g.setColor(getModel().isRollover()?new Color(255,232,150):Sprites.YELLOW);
                g.fillRect(x+3,y+3,side-6,side-6);
                g.setColor(ICON_BROWN);
                glyph.accept(g,new Rectangle(x,y,side,side));
                g.dispose();
            }
        };
        // 게임 조작 키를 빼앗지 않도록 포커스를 받지 않음
        button.setContentAreaFilled(false);button.setBorderPainted(false);button.setFocusPainted(false);
        button.setFocusable(false);button.setToolTipText(name);
        button.getAccessibleContext().setAccessibleName(name);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e->{SoundPlayer.play(SoundPlayer.Sfx.BUTTON);action.run();});
        return button;
    }
    private static final Color ICON_BROWN=new Color(126,43,27);
    private static void pixels(Graphics2D g,String[] rows,int x,int y,int pixel) {
        for(int row=0;row<rows.length;row++)for(int col=0;col<rows[row].length();col++)
            if(rows[row].charAt(col)=='1')g.fillRect(x+col*pixel,y+row*pixel,pixel,pixel);
    }
    public static void bounds(JComponent parent,JComponent child,int x,int y,int w,int h) {
        child.setBounds(x*parent.getWidth()/1200,y*parent.getHeight()/700,w*parent.getWidth()/1200,h*parent.getHeight()/700);
    }
}
