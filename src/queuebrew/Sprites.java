package queuebrew;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * View helper: loads the pixel-art PNGs in the {@code sprites} folder next to
 * this class and scales them without smoothing. A missing or unreadable picture
 * gives a plain placeholder, so the game never crashes over artwork. The
 * pictures are drawn by {@code tools/make_sprites.py}.
 */
public class Sprites {

    /** How many different customer pictures there are. */
    public static final int CUSTOMER_LOOKS = 8;

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private Sprites() {
        // static helpers only
    }

    /**
     * @param name
     *            a sprite name without ".png", for example "heart"
     * @return true if that picture can be loaded
     */
    public static boolean exists(String name) {
        return name != null
            && Sprites.class.getResource("sprites/" + name + ".png") != null;
    }

    /**
     * @param name
     *            a sprite name without ".png"
     * @return the picture, or a placeholder if there is none by that name
     */
    public static BufferedImage get(String name) {
        return CACHE.computeIfAbsent(String.valueOf(name), Sprites::load);
    }

    /**
     * @param name
     *            a sprite name
     * @param scale
     *            how many times bigger to draw it, at least 1
     * @return the picture scaled up with hard pixel edges, as an icon
     */
    public static ImageIcon icon(String name, int scale) {
        BufferedImage source = get(name);
        BufferedImage big = new BufferedImage(source.getWidth() * scale,
            source.getHeight() * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = big.createGraphics();
        draw(g, name, 0, 0, big.getWidth(), big.getHeight());
        g.dispose();
        return new ImageIcon(big);
    }

    /**
     * Draws a sprite into a rectangle with hard pixel edges.
     *
     * @param g
     *            where to draw
     * @param name
     *            a sprite name
     * @param x
     *            left edge
     * @param y
     *            top edge
     * @param width
     *            width to fill
     * @param height
     *            height to fill
     */
    public static void draw(Graphics2D g, String name, int x, int y, int width,
        int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(get(name), x, y, width, height, null);
    }

    /**
     * @param ingredient
     *            an ingredient name such as "Milk"
     * @return the sprite name for it
     */
    public static String ingredient(String ingredient) {
        return "ingredient_" + slug(ingredient);
    }

    /**
     * @param drink
     *            a drink name such as "Black Coffee"
     * @return the sprite name for it
     */
    public static String drink(String drink) {
        return "drink_" + slug(drink);
    }

    /**
     * @param customerName
     *            the customer's name, which always picks the same look
     * @param angry
     *            true for the face of someone about to walk out
     * @return the sprite name for that customer
     */
    public static String customer(String customerName, boolean angry) {
        int look = Math.floorMod(String.valueOf(customerName).hashCode(),
            CUSTOMER_LOOKS);
        return "customer" + look + (angry ? "_angry" : "");
    }

    private static String slug(String name) {
        return String.valueOf(name).toLowerCase(java.util.Locale.ROOT)
            .replace(' ', '_');
    }

    private static BufferedImage load(String name) {
        URL url = Sprites.class.getResource("sprites/" + name + ".png");
        if (url != null) {
            try {
                BufferedImage image = ImageIO.read(url);
                if (image != null) {
                    return image;
                }
            }
            catch (IOException e) {
                // fall through to the placeholder
            }
        }
        BufferedImage blank = new BufferedImage(16, 16,
            BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = blank.createGraphics();
        g.setColor(Color.GRAY);
        g.drawRect(2, 2, 11, 11);
        g.drawLine(2, 2, 13, 13);
        g.dispose();
        return blank;
    }
}
