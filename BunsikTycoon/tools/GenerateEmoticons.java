import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Generates the original PNG art used by the chat buttons and history. */
public final class GenerateEmoticons {
    public static void main(String[] args) throws Exception {
        Path directory = Path.of("BunsikTycoon/resources/emoticons");
        Files.createDirectories(directory);
        BufferedImage smile = canvas();
        Graphics2D g = smile.createGraphics();
        smooth(g);
        g.setColor(new Color(255, 197, 67));
        g.fillOval(2, 2, 28, 28);
        g.setColor(new Color(95, 56, 49));
        g.fillOval(9, 11, 3, 4);
        g.fillOval(20, 11, 3, 4);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(9, 10, 14, 13, 205, 130, Arc2D.OPEN));
        g.dispose();
        ImageIO.write(smile, "png", directory.resolve("smile.png").toFile());

        BufferedImage heart = canvas();
        g = heart.createGraphics();
        smooth(g);
        Path2D shape = new Path2D.Double();
        shape.moveTo(16, 28);
        shape.curveTo(12, 24, 2, 17, 2, 11);
        shape.curveTo(2, 3, 12, 1, 16, 8);
        shape.curveTo(20, 1, 30, 3, 30, 11);
        shape.curveTo(30, 17, 20, 24, 16, 28);
        shape.closePath();
        g.setColor(new Color(237, 87, 117));
        g.fill(shape);
        g.dispose();
        ImageIO.write(heart, "png", directory.resolve("heart.png").toFile());
    }

    private static BufferedImage canvas() { return new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB); }
    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }
}
