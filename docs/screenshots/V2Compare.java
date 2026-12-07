import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Places reference and the two GamePanel captures at the same 1200x700 size. */
public final class V2Compare {
    public static void main(String[] paths) throws Exception {
        var canvas = new BufferedImage(3600, 742, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setColor(new Color(40, 26, 19));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        String[] labels = {"v2 reference", "before", "after"};
        for (int i = 0; i < 3; i++) {
            g.drawString(labels[i], i * 1200 + 12, 29);
            var image = ImageIO.read(new File(paths[i]));
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image, i * 1200, 42, 1200, 700, null);
        }
        g.dispose();
        ImageIO.write(canvas, "png", new File(paths[3]));
    }
}
