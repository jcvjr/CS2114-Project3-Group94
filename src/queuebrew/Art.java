package queuebrew;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

/**
 * The custom-painted pieces of the view. Each one reads what it needs from
 * {@link GameInfo} at the moment it paints, so none keeps a copy of the game.
 */
class Art {

    static final Color DARK_WOOD = new Color(62, 40, 28);
    static final Color WOOD = new Color(128, 84, 54);
    static final Color CREAM = new Color(251, 242, 224);
    static final Color CARAMEL = new Color(214, 146, 70);
    static final Color CHALKBOARD = new Color(44, 62, 54);
    static final Color INK = new Color(45, 28, 22);

    private static final int PATIENCE_WARNING_SECONDS = 5;

    private Art() {
        // nested classes only
    }

    static Font font(int size) {
        return new Font(Font.DIALOG, Font.BOLD, size);
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    /** The coffee shop behind the line of customers. */
    static class ShopScene extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Sprites.draw(g2, "scene", 0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /**
     * Draws one customer in the line: their order in a speech bubble, their
     * sprite and name, and for the front customer a patience bar.
     */
    static class CustomerRenderer extends JComponent
        implements ListCellRenderer<Customer> {

        private final GameInfo info;
        private Customer customer;
        private int index;

        CustomerRenderer(GameInfo info) {
            this.info = info;
        }

        @Override
        public CustomerRenderer getListCellRendererComponent(
            JList<? extends Customer> list, Customer value, int position,
            boolean selected, boolean focused) {
            customer = value;
            index = position;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth();
            int bottom = getHeight();
            int left = info.getFrontPatienceLeft();
            boolean front = index == 0;
            boolean angry = front && left <= PATIENCE_WARNING_SECONDS;

            // speech bubble with the drink they want
            g2.setColor(front ? new Color(255, 236, 170) : Color.WHITE);
            g2.fillRoundRect(w / 2 - 30, 4, 60, 54, 18, 18);
            g2.fillPolygon(new int[] { w / 2 - 6, w / 2 + 6, w / 2 },
                new int[] { 56, 56, 68 }, 3);
            g2.setColor(INK);
            g2.drawRoundRect(w / 2 - 30, 4, 60, 54, 18, 18);
            Sprites.draw(g2, Sprites.drink(customer.getOrder().getDrink()),
                w / 2 - 24, 7, 48, 48);

            int spriteTop = bottom - 36 * 3 - 30;
            Sprites.draw(g2, Sprites.customer(customer.getName(), angry),
                w / 2 - 36, spriteTop, 72, 108);

            // name tag
            g2.setFont(font(12));
            FontMetrics metrics = g2.getFontMetrics();
            String tag = (index + 1) + ". " + customer.getName();
            int tagWidth = metrics.stringWidth(tag) + 12;
            g2.setColor(CREAM);
            g2.fillRoundRect((w - tagWidth) / 2, bottom - 28, tagWidth, 18, 9,
                9);
            g2.setColor(INK);
            g2.drawString(tag, (w - tagWidth) / 2 + 6, bottom - 15);

            if (front && info.getPatienceSeconds() > 0) {
                double share = Math.min(1.0,
                    left / (double) info.getPatienceSeconds());
                g2.setColor(INK);
                g2.fillRect(w / 2 - 31, bottom - 8, 62, 8);
                g2.setColor(angry ? new Color(222, 62, 52)
                    : new Color(96, 190, 96));
                g2.fillRect(w / 2 - 30, bottom - 7, (int) (60 * share), 6);
            }
            g2.dispose();
        }
    }

    /** The player's mug, filled with a coloured layer for each ingredient. */
    static class CupView extends JComponent {

        private final GameInfo info;

        CupView(GameInfo info) {
            this.info = info;
            setPreferredSize(new Dimension(130, 140));
        }

        private static Color colorOf(String ingredient) {
            switch (ingredient) {
                case "Coffee":
                    return new Color(86, 52, 32);
                case "Espresso":
                    return new Color(54, 30, 18);
                case "Milk":
                    return new Color(246, 240, 228);
                case "Foam":
                    return new Color(255, 250, 238);
                case "Chocolate":
                    return new Color(132, 76, 46);
                case "Vanilla":
                    return new Color(250, 220, 140);
                default:
                    return new Color(212, 134, 40);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int x = 18;
            int top = 16;
            int width = 74;
            int height = 108;
            // handle and glass
            g2.setColor(CREAM);
            g2.setStroke(new java.awt.BasicStroke(7));
            g2.drawArc(x + width - 16, top + 24, 36, 52, -90, 180);
            g2.setColor(new Color(255, 255, 255, 60));
            g2.fillRoundRect(x, top, width, height, 18, 18);

            List<String> cup = info.getCup();
            int layer = (height - 8) / 6;
            int y = top + height - 4;
            for (String ingredient : cup) {
                y -= layer;
                g2.setColor(colorOf(ingredient));
                g2.fillRect(x + 4, y, width - 8, layer);
                Sprites.draw(g2, Sprites.ingredient(ingredient),
                    x + width / 2 - 9, y - 1, 18, 18);
            }
            g2.setColor(CREAM);
            g2.setStroke(new java.awt.BasicStroke(4));
            g2.drawRoundRect(x, top, width, height, 18, 18);
            g2.dispose();
        }
    }

    /** One heart for each life left. */
    static class Hearts extends JComponent {

        private final GameInfo info;

        Hearts(GameInfo info) {
            this.info = info;
            setPreferredSize(new Dimension(110, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            for (int i = 0; i < info.getLives(); i++) {
                Sprites.draw(g2, "heart", i * 34, 1, 32, 32);
            }
            g2.dispose();
        }
    }

    /** A chunky coloured button with its picture above its text. */
    static class SpriteButton extends JButton {

        private final Color face;

        SpriteButton(String text, Color face) {
            super(text);
            this.face = face;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(font(12));
            setForeground(INK);
            setVerticalTextPosition(SwingConstants.BOTTOM);
            setHorizontalTextPosition(SwingConstants.CENTER);
            setMargin(new java.awt.Insets(6, 8, 8, 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            boolean down = getModel().isPressed();
            int push = down ? 3 : 0;
            g2.setColor(DARK_WOOD.darker());
            g2.fillRoundRect(1, 4, getWidth() - 2, getHeight() - 4, 16, 16);
            g2.setColor(isEnabled() ? face : new Color(170, 160, 150));
            g2.fillRoundRect(1, push, getWidth() - 2, getHeight() - 5, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
