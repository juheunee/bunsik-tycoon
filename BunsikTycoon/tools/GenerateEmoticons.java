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
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(7, 9, 8, 5, 0, 150, Arc2D.OPEN));
        g.draw(new Arc2D.Double(17, 9, 8, 5, 30, 150, Arc2D.OPEN));
        g.fillOval(10, 17, 12, 9);
        g.setColor(new Color(232, 105, 112));
        g.fillOval(13, 22, 6, 3);
        g.setColor(new Color(57, 159, 237));
        g.fillOval(4, 14, 4, 9);
        g.fillOval(24, 14, 4, 9);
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

        BufferedImage brokenHeart = canvas();
        g = brokenHeart.createGraphics();
        smooth(g);
        Path2D leftHalf = new Path2D.Double();
        leftHalf.moveTo(14, 29);
        leftHalf.curveTo(10, 25, 2, 18, 2, 11);
        leftHalf.curveTo(2, 3, 12, 1, 16, 8);
        leftHalf.lineTo(12, 13);
        leftHalf.lineTo(16, 17);
        leftHalf.lineTo(12, 21);
        leftHalf.closePath();
        Path2D rightHalf = new Path2D.Double();
        rightHalf.moveTo(18, 8);
        rightHalf.curveTo(22, 1, 30, 3, 30, 11);
        rightHalf.curveTo(30, 18, 22, 25, 18, 29);
        rightHalf.lineTo(15, 21);
        rightHalf.lineTo(19, 17);
        rightHalf.lineTo(15, 13);
        rightHalf.closePath();
        g.setColor(new Color(229, 76, 111));
        g.fill(leftHalf);
        g.setColor(new Color(245, 102, 129));
        g.fill(rightHalf);
        g.dispose();
        ImageIO.write(brokenHeart, "png", directory.resolve("broken-heart.png").toFile());

        BufferedImage cry = canvas();
        g = cry.createGraphics();
        smooth(g);
        g.setColor(new Color(255, 197, 67));
        g.fillOval(2, 2, 28, 28);
        g.setColor(new Color(95, 56, 49));
        g.fillOval(9, 11, 3, 4);
        g.fillOval(20, 11, 3, 4);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(11, 19, 10, 9, 25, 130, Arc2D.OPEN));
        g.setColor(new Color(55, 157, 232));
        Path2D tear = new Path2D.Double();
        tear.moveTo(9, 15);
        tear.curveTo(8, 18, 6, 21, 6, 23);
        tear.curveTo(6, 27, 12, 27, 12, 23);
        tear.curveTo(12, 21, 10, 18, 9, 15);
        tear.closePath();
        g.fill(tear);
        g.fillOval(22, 17, 4, 8);
        g.dispose();
        ImageIO.write(cry, "png", directory.resolve("cry.png").toFile());
    }

    private static BufferedImage canvas() { return new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB); }
    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }
}
