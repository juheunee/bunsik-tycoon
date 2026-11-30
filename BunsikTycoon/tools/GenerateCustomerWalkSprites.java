import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Original transparent leg poses that fit the existing Java2D customer drawing. */
public final class GenerateCustomerWalkSprites {
    public static void main(String[] args) throws Exception {
        Path output = Path.of("BunsikTycoon/resources/sprites");
        Files.createDirectories(output);
        for (int frame = 0; frame < 2; frame++) {
            BufferedImage image = new BufferedImage(36, 26, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(60, 45, 35));
            g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int leftFoot = frame == 0 ? 7 : 15;
            int rightFoot = frame == 0 ? 29 : 21;
            g.drawLine(12, 7, leftFoot, 21);
            g.drawLine(24, 7, rightFoot, 21);
            g.dispose();
            ImageIO.write(image, "png", output.resolve("customer-step-" + frame + ".png").toFile());
        }
    }
}
