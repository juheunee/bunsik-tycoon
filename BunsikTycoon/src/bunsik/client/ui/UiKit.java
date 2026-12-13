package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.common.Menu;
import java.awt.*;
import javax.swing.*;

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
        int i=0;for(Menu menu:Menu.values())Sprites.plate(g,menu,200+(i++)*200,619,82);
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
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->action.run());return b;
    }
    public static JButton helpButton(Runnable action) {
        JButton button=new JButton("?") {
            private final String[] pixels={"01110","10001","00001","00110","00100","00000","00100"};
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g=(Graphics2D)graphics.create();
                int side=Math.min(getWidth(),getHeight())-2;
                int x=(getWidth()-side)/2,y=(getHeight()-side)/2;
                // 빨간 상단 바, 차양 위에서도 눈에 띄도록 노란 바탕에 갈색 물음표 (마우스를 올리면 연한 노랑)
                g.setColor(new Color(126,43,27));g.fillRect(x,y,side,side);
                g.setColor(getModel().isRollover()?new Color(255,232,150):Sprites.YELLOW);
                g.fillRect(x+3,y+3,side-6,side-6);
                int pixel=Math.max(2,(side-12)/7);
                int glyphX=getWidth()/2-pixel*5/2,glyphY=getHeight()/2-pixel*7/2;
                g.setColor(new Color(126,43,27));
                for(int row=0;row<pixels.length;row++)for(int col=0;col<5;col++)
                    if(pixels[row].charAt(col)=='1')g.fillRect(glyphX+col*pixel,glyphY+row*pixel,pixel,pixel);
                g.dispose();
            }
        };
        button.setContentAreaFilled(false);button.setBorderPainted(false);button.setFocusPainted(false);
        button.setFocusable(false);button.setToolTipText("도움말");
        button.getAccessibleContext().setAccessibleName("도움말");
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e->action.run());
        return button;
    }
    public static void bounds(JComponent parent,JComponent child,int x,int y,int w,int h) {
        child.setBounds(x*parent.getWidth()/1200,y*parent.getHeight()/700,w*parent.getWidth()/1200,h*parent.getHeight()/700);
    }
}
