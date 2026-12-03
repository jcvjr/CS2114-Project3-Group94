package queuebrew;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * View: draws what {@link GameInfo} reports with pixel-art sprites and passes
 * the player's clicks (ingredients, Clear Cup, Complete Order, Play Again) to
 * the controller. Keeps no copy of the game state between redraws.
 *
 * The window has two screens: the game, and a win/lose screen that replaces it
 * when the game ends. Components have names (for example "completeButton") so
 * tests can find them.
 */
public class QueueBrewGUI implements GameListener {

    private static final String GAME_SCREEN = "gameScreen";
    private static final String END_SCREEN = "endScreen";

    private final GameInfo info;
    private final QueueBrew controller;
    private boolean dayDialogOpen;
    private final JFrame frame;
    private final CardLayout cards;
    private final JPanel screens;
    private final JPanel gameScreen;
    private final JPanel endScreen;
    private final JLabel endIconLabel;
    private final JLabel endTitleLabel;
    private final JLabel endDetailLabel;
    private final JLabel endStatsLabel;
    private final JLabel dayLabel;
    private final JLabel timeLabel;
    private final JLabel livesLabel;
    private final JLabel queueCountLabel;
    private final JLabel messageLabel;
    private final JLabel cupLabel;
    private final JLabel patienceLabel;
    private final DefaultListModel<Customer> queueModel;
    private final Art.Hearts hearts;
    private final Art.CupView cupView;
    private final List<JButton> ingredientButtons;
    private final JButton clearButton;
    private final JButton completeButton;

    /**
     * Builds the window and draws the starting state.
     *
     * @param info
     *            read-only access to the game
     * @param controller
     *            told when the player clicks something
     */
    public QueueBrewGUI(GameInfo info, QueueBrew controller) {
        this.info = info;
        this.controller = controller;
        frame = new JFrame("Queue Brew");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImage(Sprites.icon("logo", 2).getImage());

        cards = new CardLayout();
        screens = new JPanel(cards);
        gameScreen = new JPanel(new BorderLayout());
        gameScreen.setName(GAME_SCREEN);

        // ---- top bar
        dayLabel = hudLabel("dayLabel", "calendar");
        timeLabel = hudLabel("timeLabel", "clock");
        livesLabel = hudLabel("livesLabel", null);
        queueCountLabel = hudLabel("queueCountLabel", "people");
        hearts = new Art.Hearts(info);
        JPanel lives = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        lives.setOpaque(false);
        lives.add(livesLabel);
        lives.add(hearts);
        JPanel top = new JPanel(new GridLayout(1, 4));
        top.setBackground(Art.DARK_WOOD);
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        top.add(dayLabel);
        top.add(timeLabel);
        top.add(lives);
        top.add(queueCountLabel);
        gameScreen.add(top, BorderLayout.NORTH);

        // ---- the shop with the line of customers, front at the counter
        queueModel = new DefaultListModel<>();
        JList<Customer> queueList = new JList<>(queueModel);
        queueList.setName("queueList");
        queueList.setCellRenderer(new Art.CustomerRenderer(info));
        queueList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        queueList.setVisibleRowCount(1);
        queueList.setFixedCellWidth(90);
        queueList.setFixedCellHeight(214);
        queueList.setOpaque(false);
        queueList.setFocusable(false);
        queueList.setBorder(BorderFactory.createEmptyBorder(0, 78, 12, 0));
        JPanel shop = new Art.ShopScene();
        shop.setLayout(new BorderLayout());
        shop.add(queueList, BorderLayout.SOUTH);
        gameScreen.add(shop, BorderLayout.CENTER);

        gameScreen.add(menuBoard(), BorderLayout.EAST);

        // ---- the counter: messages, the cup, ingredients and actions
        patienceLabel = centered("patienceLabel", 13);
        messageLabel = centered("messageLabel", 15);
        cupLabel = centered("cupLabel", 13);
        JPanel status = new JPanel(new GridLayout(3, 1));
        status.setOpaque(false);
        status.add(messageLabel);
        status.add(patienceLabel);
        status.add(cupLabel);

        ingredientButtons = new ArrayList<>();
        JPanel ingredients = new JPanel(new FlowLayout(FlowLayout.CENTER, 6,
            4));
        ingredients.setOpaque(false);
        for (String name : info.getIngredients()) {
            JButton button = new Art.SpriteButton(name, Art.CREAM);
            button.setName("ingredient-" + name);
            button.setIcon(Sprites.icon(Sprites.ingredient(name), 2));
            button.setPreferredSize(new Dimension(92, 82));
            button.addActionListener(e -> controller.onIngredientClicked(name));
            ingredientButtons.add(button);
            ingredients.add(button);
        }
        clearButton = new Art.SpriteButton("Clear Cup",
            new java.awt.Color(232, 150, 130));
        clearButton.setName("clearButton");
        clearButton.setFont(Art.font(15));
        clearButton.addActionListener(e -> controller.onClearCupClicked());
        completeButton = new Art.SpriteButton("Complete Order",
            new java.awt.Color(150, 206, 130));
        completeButton.setName("completeButton");
        completeButton.setFont(Art.font(15));
        completeButton.addActionListener(e -> controller.onCompleteClicked());
        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(400, 46));
        actions.add(clearButton);
        actions.add(completeButton);

        JPanel station = new JPanel(new BorderLayout(0, 4));
        station.setOpaque(false);
        station.add(status, BorderLayout.NORTH);
        station.add(ingredients, BorderLayout.CENTER);
        station.add(actions, BorderLayout.SOUTH);

        cupView = new Art.CupView(info);
        JPanel counter = new JPanel(new BorderLayout(8, 0));
        counter.setBackground(Art.WOOD);
        counter.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(8, 0, 0, 0, Art.CARAMEL),
            BorderFactory.createEmptyBorder(6, 10, 10, 10)));
        counter.add(cupView, BorderLayout.WEST);
        counter.add(station, BorderLayout.CENTER);
        counter.setPreferredSize(new Dimension(980, 256));
        gameScreen.add(counter, BorderLayout.SOUTH);

        // ---- win / lose screen
        endScreen = new JPanel(new GridBagLayout());
        endScreen.setName(END_SCREEN);
        endScreen.setBackground(Art.DARK_WOOD);
        endIconLabel = centered("endIconLabel", 12);
        endTitleLabel = centered("endTitleLabel", 54);
        endDetailLabel = centered("endDetailLabel", 18);
        endStatsLabel = centered("endStatsLabel", 18);
        JButton playAgainButton = new Art.SpriteButton("Play Again",
            Art.CARAMEL);
        playAgainButton.setName("playAgainButton");
        playAgainButton.setFont(Art.font(20));
        playAgainButton.setPreferredSize(new Dimension(220, 60));
        playAgainButton.addActionListener(e -> controller.onPlayAgainClicked());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 10, 10, 10);
        endScreen.add(endIconLabel, c);
        endScreen.add(endTitleLabel, c);
        endScreen.add(endDetailLabel, c);
        endScreen.add(endStatsLabel, c);
        endScreen.add(playAgainButton, c);

        screens.add(gameScreen, GAME_SCREEN);
        screens.add(endScreen, END_SCREEN);
        frame.add(screens);

        frame.setSize(1000, 724);
        frame.setMinimumSize(new Dimension(1000, 710));
        frame.setLocationRelativeTo(null);
        gameChanged();
    }

    private static JLabel hudLabel(String name, String sprite) {
        JLabel label = centered(name, 16);
        if (sprite != null) {
            label.setIcon(Sprites.icon(sprite, 2));
            label.setIconTextGap(8);
        }
        return label;
    }

    private static JLabel centered(String name, int size) {
        JLabel label = new JLabel(" ", SwingConstants.CENTER);
        label.setName(name);
        label.setFont(Art.font(size));
        label.setForeground(Art.CREAM);
        return label;
    }

    /** The chalkboard of recipes: each drink with pictures of what goes in. */
    private JPanel menuBoard() {
        JPanel board = new JPanel();
        board.setName("menuBoard");
        board.setLayout(new BoxLayout(board, BoxLayout.Y_AXIS));
        board.setBackground(Art.CHALKBOARD);
        board.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(6, 6, 6, 6, Art.WOOD),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        board.setPreferredSize(new Dimension(300, 100));
        JLabel title = new JLabel("MENU");
        title.setFont(Art.font(18));
        title.setForeground(Art.CREAM);
        title.setAlignmentX(0f);
        board.add(title);
        // each line from the model reads "Drink: Ingredient + Ingredient"
        for (String line : info.getRecipeCard()) {
            String[] parts = line.split(": ", 2);
            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setOpaque(false);
            row.setAlignmentX(0f);
            row.add(new JLabel(Sprites.icon(Sprites.drink(parts[0]), 2)),
                BorderLayout.WEST);

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel drink = new JLabel(parts[0]);
            drink.setFont(Art.font(12));
            drink.setForeground(Art.CREAM);
            drink.setAlignmentX(0f);
            JPanel pictures = new JPanel(new FlowLayout(FlowLayout.LEFT, 2,
                0));
            pictures.setOpaque(false);
            pictures.setAlignmentX(0f);
            for (String item : parts.length > 1 ? parts[1].split(" \\+ ")
                : new String[0]) {
                JLabel picture = new JLabel(
                    Sprites.icon(Sprites.ingredient(item), 1));
                picture.setToolTipText(item);
                pictures.add(picture);
            }
            text.add(drink);
            text.add(pictures);
            row.add(text, BorderLayout.CENTER);
            board.add(row);
        }
        board.add(Box.createVerticalGlue());
        return board;
    }

    /**
     * Makes the game window visible.
     */
    public void display() {
        frame.setVisible(true);
    }

    /** @return the window, so tests in this package can look inside it */
    JFrame getFrame() {
        return frame;
    }

    @Override
    public void gameChanged() {
        if (info.getStatus() != GameStatus.PLAYING) {
            showEndScreen();
            return;
        }
        cards.show(screens, GAME_SCREEN);

        dayLabel.setText("Day " + info.getDay() + " of "
            + info.getTotalDays());
        timeLabel.setText("Time left: "
            + TimeUtil.formatTime(info.getSecondsLeftInDay()));
        livesLabel.setText("Lives: " + info.getLives());
        queueCountLabel.setText("In line: " + info.getQueueSize() + " / "
            + info.getQueueCapacity());

        queueModel.clear();
        for (Customer customer : info.getWaitingCustomers()) {
            queueModel.addElement(customer);
        }

        List<String> cup = info.getCup();
        cupLabel.setText(cup.isEmpty() ? "Cup: (empty)"
            : "Cup: " + String.join(" + ", cup));

        patienceLabel.setText(info.getFrontPatienceLeft() > 0
            ? "Front customer will leave in " + info.getFrontPatienceLeft() + "s"
            : " ");

        String text = info.getMessage();
        if (info.getPenaltySecondsLeft() > 0) {
            text = "Wrong order! Cleaning up the spill: "
                + info.getPenaltySecondsLeft() + "s";
        }
        messageLabel.setText(text.isEmpty() ? " " : text);
        messageLabel.setIcon(info.getPenaltySecondsLeft() > 0
            ? Sprites.icon("spilled", 1) : null);

        boolean canAct = !info.isBetweenDays()
            && info.getPenaltySecondsLeft() == 0;
        completeButton.setEnabled(canAct);
        clearButton.setEnabled(canAct);
        for (JButton button : ingredientButtons) {
            button.setEnabled(canAct);
        }
        hearts.repaint();
        cupView.repaint();
        gameScreen.repaint();

        if (info.isBetweenDays() && !dayDialogOpen) {
            SwingUtilities.invokeLater(this::showDayCompleteDialog);
        }
    }

    /** Replaces the game with the win or lose screen. */
    private void showEndScreen() {
        boolean won = info.getStatus() == GameStatus.WON;
        endIconLabel.setText("");
        endIconLabel.setIcon(Sprites.icon(won ? "trophy" : "spilled", 5));
        endTitleLabel.setText(won ? "YOU WIN!" : "GAME OVER");
        if (won) {
            endDetailLabel.setText("You kept the shop running for all "
                + info.getTotalDays() + " days.");
            endStatsLabel.setText("Lives left: " + info.getLives());
        }
        else {
            endDetailLabel.setText(info.getMessage().isEmpty()
                ? "You ran out of lives." : info.getMessage());
            endStatsLabel.setText("You reached day " + info.getDay() + " of "
                + info.getTotalDays() + ".");
        }
        cards.show(screens, END_SCREEN);
    }

    /** Shows the end-of-day popup, then tells the controller to go on. */
    private void showDayCompleteDialog() {
        if (dayDialogOpen || !info.isBetweenDays()) {
            return;
        }
        dayDialogOpen = true;
        int finished = info.getDay() - 1;
        JOptionPane.showMessageDialog(frame,
            "Congratulations! You completed day " + finished + ".\n"
                + (info.getMessage().isEmpty() ? "" : info.getMessage() + "\n")
                + "Lives left: " + info.getLives() + "\n"
                + "The shop closes for the night and the line clears.\n\n"
                + "Click OK to start day " + info.getDay() + ".",
            "Day " + finished + " complete", JOptionPane.INFORMATION_MESSAGE,
            Sprites.icon("trophy", 3));
        dayDialogOpen = false;
        controller.onNextDayClicked();
    }
}
