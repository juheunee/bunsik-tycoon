package bunsik.client.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** FREE v1.0 원본은 배포하지 않고 로컬 ZIP에서 한 번만 읽는다. */
public record DowntownInterior(BufferedImage floor, BufferedImage wall, BufferedImage table,
                               BufferedImage counter, BufferedImage cups, BufferedImage plant) {
    public static final DowntownInterior PREVIEW = load();

    private static DowntownInterior load() {
        String path = System.getProperty("bunsik.downtown");
        if (path == null) return null;
        try (var zip = new ZipFile(path)) {
            String objects = "singles/16/";
            return new DowntownInterior(
                    read(zip, "tiles/floors").getSubimage(0, 48, 16, 16),
                    read(zip, "tiles/wallface").getSubimage(32, 64, 16, 32),
                    read(zip, objects + "table_rect_S"), read(zip, objects + "counter_S"),
                    read(zip, objects + "cups_stack_S"), read(zip, objects + "plant_small_S"));
        } catch (IOException | java.awt.image.RasterFormatException e) {
            System.err.println("Downtown FREE 시안을 열 수 없어 기본 화면을 사용합니다. " + e);
            return null;
        }
    }

    private static BufferedImage read(ZipFile zip, String name) throws IOException {
        var entry = zip.getEntry("DowntownEats_FREE/" + name + ".png");
        if (entry == null) throw new IOException(name);
        try (var input = zip.getInputStream(entry)) {
            var image = ImageIO.read(input);
            if (image == null) throw new IOException(name);
            return image;
        }
    }
}
