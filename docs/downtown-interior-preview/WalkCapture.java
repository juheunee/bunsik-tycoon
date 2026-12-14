import bunsik.client.ui.GamePanel;
import bunsik.common.Menu;
import bunsik.common.StoreSnapshot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** 실제 GamePanel을 연속 렌더링하고 셰프 주변만 같은 크기로 잘라 비교한다. */
public class WalkCapture {
    public static void main(String[] args) throws Exception {
        var strip = new BufferedImage(1080, 600, BufferedImage.TYPE_INT_RGB);
        SwingUtilities.invokeAndWait(() -> {
            var panel = new GamePanel(message -> {}, () -> {});
            panel.setSize(1200,700);
            panel.setBlocked(false);
            var base = StoreSnapshot.empty();
            var hands = List.of(new StoreSnapshot.Hand(Menu.GIMBAP,false),
                    new StoreSnapshot.Hand(Menu.TTEOKBOKKI,false));
            int[][] directions={{1,0},{0,1},{-1,0},{0,-1}};
            int x=262,y=275;
            var g=strip.createGraphics();
            for(int row=0;row<4;row++){
                int[] d=directions[row];
                for(int col=-1;col<6;col++){
                    if(col<0 && row>0)continue;
                    if(col>=0){x+=d[0]*8;y+=d[1]*8;}
                    panel.setState(new StoreSnapshot(0,90000,10,0,0,100,x,y,d[0]<0,
                            hands,base.stations(),base.tables(),base.queue()));
                    var frame=new BufferedImage(1200,700,BufferedImage.TYPE_INT_RGB);
                    var canvas=frame.createGraphics();
                    panel.paint(canvas);
                    canvas.dispose();
                    if(col<0)continue;
                    int sx=130+(int)Math.round(x*940.0/640)-90;
                    int sy=98+(int)Math.round(y*566.0/480)-75;
                    g.drawImage(frame,col*180,row*150,col*180+180,row*150+150,sx,sy,sx+180,sy+150,null);
                }
            }
            g.dispose();
        });
        ImageIO.write(strip,"png",new File(args[0]));
    }
}
