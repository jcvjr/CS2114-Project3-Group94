package queuebrew;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The game model: the line, lives, day, clock, arrivals and win/lose rules.
 * Knows nothing about Swing or the controller; its only outward call is
 * {@link GameListener#gameChanged()}.
 */
public class GameState implements GameInfo {

    /** Lives the player starts with. */
    public static final int STARTING_LIVES = 3;
    /** Number of days in a game. */
    public static final int TOTAL_DAYS = 7;
    /** Length of each day in seconds. */
    public static final int SECONDS_PER_DAY = 60;
    /** Number of slots in the line. */
    public static final int QUEUE_CAPACITY = 6;
    /** Seconds between arrivals on day 1. */
    public static final int START_ARRIVAL_INTERVAL_SECONDS = 8;
    /**
     * Average seconds between arrivals on the final day. The interval shrinks
     * evenly from the day 1 value to this one.
     */
    public static final int FINAL_DAY_ARRIVAL_INTERVAL_SECONDS = 3;
    /**
     * Most a gap between arrivals can vary from the day's interval, in seconds.
     * Later days vary less: about a third of the interval, at least 1, so the
     * final day's gaps are 2 to 4 seconds.
     */
    public static final int ARRIVAL_JITTER_SECONDS = 2;
    /** No customer arrives during the last this-many seconds of a day. */
    public static final int CLOSING_SECONDS_WITHOUT_ARRIVALS = 3;
    /** No two customers ever arrive closer together than this. */
    public static final int MIN_ARRIVAL_GAP_SECONDS = 2;

    /** Message when the player completes an order with nobody in line. */
    public static final String EMPTY_MESSAGE =
        "Queue is empty, cannot remove orders at this time.";
    /** Message when a customer arrives to a full line. */
    public static final String TURNED_AWAY_MESSAGE =
        "The line was full - a customer was turned away!";

    /** Most ingredients a cup can hold. */
    public static final int CUP_CAPACITY = 6;
    /** Message when the player tries to complete with an empty cup. */
    public static final String EMPTY_CUP_MESSAGE =
        "The cup is empty - add ingredients first.";
    /** Message when the cup does not match the front order. */
    public static final String WRONG_ORDER_MESSAGE =
        "Wrong order! The cup was dumped - try again.";
    /** Seconds the player is locked out after serving a wrong order. */
    public static final int WRONG_ORDER_PENALTY_SECONDS = 3;
    /** Seconds the customer at the front waits before walking out. */
    public static final int PATIENCE_SECONDS = 15;
    /** Message when the player adds to a full cup. */
    public static final String CUP_FULL_MESSAGE = "The cup is full.";

    private static final String[] NAMES = { "Alex", "Sam", "Mia", "Jordan",
        "Riley", "Taylor", "Casey", "Morgan", "Jamie", "Avery" };

    private final Line line;
    private final List<String> cup;
    private final Random random;
    private final List<GameListener> listeners;
    private int lives;
    private int day;
    private int secondsLeftInDay;
    private int secondsSinceArrival;
    private int penaltySecondsLeft;
    private final int arrivalJitter;
    private final int patienceSeconds;
    private int frontPatienceLeft;
    private int currentArrivalInterval;
    private boolean betweenDays;
    private GameStatus status;
    private String message;

    /**
     * Creates a new game with its own Random.
     */
    public GameState() {
        this(new Random());
    }

    /**
     * Creates a new game using the given Random so arrivals can be repeated in
     * tests.
     *
     * @param random
     *            the source of random names and drinks
     * @throws IllegalArgumentException
     *             if random is null
     */
    public GameState(Random random) {
        this(random, ARRIVAL_JITTER_SECONDS);
    }

    /**
     * Creates a new game with a chosen amount of randomness in the gaps between
     * arrivals. Tests pass 0 to get exact, repeatable timing.
     *
     * @param random
     *            the source of random names, drinks and arrival gaps
     * @param arrivalJitterSeconds
     *            each gap is the day's interval plus or minus up to this many
     *            seconds
     * @throws IllegalArgumentException
     *             if random is null or arrivalJitterSeconds is negative
     */
    public GameState(Random random, int arrivalJitterSeconds) {
        this(random, arrivalJitterSeconds, PATIENCE_SECONDS);
    }

    /**
     * Creates a new game with a chosen arrival jitter and front-customer
     * patience. Tests that are not about patience pass a very large value so
     * nobody walks out.
     *
     * @param random
     *            the source of random names, drinks and arrival gaps
     * @param arrivalJitterSeconds
     *            each gap is the day's interval plus or minus up to this many
     *            seconds
     * @param patienceSeconds
     *            how long the customer at the front waits before walking out
     * @throws IllegalArgumentException
     *             if random is null, arrivalJitterSeconds is negative, or
     *             patienceSeconds is not positive
     */
    public GameState(Random random, int arrivalJitterSeconds,
        int patienceSeconds) {
        if (patienceSeconds <= 0) {
            throw new IllegalArgumentException("patience must be positive");
        }
        this.patienceSeconds = patienceSeconds;
        frontPatienceLeft = patienceSeconds;
        if (random == null) {
            throw new IllegalArgumentException("random must not be null");
        }
        if (arrivalJitterSeconds < 0) {
            throw new IllegalArgumentException("jitter must not be negative");
        }
        this.random = random;
        arrivalJitter = arrivalJitterSeconds;
        line = new Line(QUEUE_CAPACITY);
        cup = new ArrayList<>();
        listeners = new ArrayList<>();
        resetState();
    }

    /** Puts every part of the game back to a fresh day 1. */
    private void resetState() {
        line.clear();
        cup.clear();
        lives = STARTING_LIVES;
        day = 1;
        secondsLeftInDay = SECONDS_PER_DAY;
        secondsSinceArrival = 0;
        penaltySecondsLeft = 0;
        frontPatienceLeft = patienceSeconds;
        betweenDays = false;
        status = GameStatus.PLAYING;
        message = "";
        currentArrivalInterval = nextArrivalInterval(day);
    }

    /**
     * Starts a brand-new game: day 1, full lives, an empty line and cup. The
     * registered listeners stay registered and are told about the new state.
     * Works from any state, so it is safe to call mid-game too.
     */
    public void restart() {
        resetState();
        notifyListeners();
    }

    /**
     * Registers a listener to be told whenever the state changes.
     *
     * @param listener
     *            the listener
     * @throws IllegalArgumentException
     *             if listener is null
     */
    public void addListener(GameListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        listeners.add(listener);
    }

    /**
     * Advances the game by one second. Does nothing if the game is over or the
     * game is paused between days.
     */
    public void tick() {
        if (status != GameStatus.PLAYING || betweenDays) {
            return;
        }
        message = "";
        if (penaltySecondsLeft > 0) {
            penaltySecondsLeft--;
        }
        // Only the customer at the front is impatient, so nobody is ever
        // removed from the middle of the line and FIFO order is kept.
        if (!line.isEmpty()) {
            frontPatienceLeft--;
            if (frontPatienceLeft <= 0) {
                frontWalksOut();
                if (status != GameStatus.PLAYING) {
                    notifyListeners();
                    return;
                }
            }
        }
        secondsLeftInDay--;
        secondsSinceArrival++;
        // nobody arrives in the last few seconds of the day
        if (secondsLeftInDay >= CLOSING_SECONDS_WITHOUT_ARRIVALS
            && secondsSinceArrival >= currentArrivalInterval) {
            secondsSinceArrival = 0;
            addArrival();
            currentArrivalInterval = nextArrivalInterval(day);
        }
        if (status == GameStatus.PLAYING && secondsLeftInDay == 0) {
            endDay();
        }
        notifyListeners();
    }

    /**
     * Adds one ingredient to the cup.
     *
     * @param ingredient
     *            an ingredient from the menu
     * @return true if added; false if the cup is full or the game is over
     * @throws IllegalArgumentException
     *             if ingredient is null or not on the menu
     */
    public boolean addIngredient(String ingredient) {
        if (!Menu.isIngredient(ingredient)) {
            throw new IllegalArgumentException("unknown ingredient: "
                + ingredient);
        }
        if (status != GameStatus.PLAYING || betweenDays || penaltySecondsLeft > 0) {
            return false;
        }
        if (cup.size() >= CUP_CAPACITY) {
            message = CUP_FULL_MESSAGE;
            notifyListeners();
            return false;
        }
        cup.add(ingredient);
        message = "";
        notifyListeners();
        return true;
    }

    /**
     * Empties the cup. Does nothing if the game is over or the player is
     * serving a wrong-order penalty.
     */
    public void clearCup() {
        if (status != GameStatus.PLAYING || betweenDays || penaltySecondsLeft > 0) {
            return;
        }
        cup.clear();
        message = "";
        notifyListeners();
    }

    /**
     * Serves the front customer if the cup matches their recipe. A wrong cup
     * is dumped, the customer keeps waiting, and the player cannot act for
     * {@link #WRONG_ORDER_PENALTY_SECONDS} seconds; no life is lost.
     *
     * @return true if the front customer was served; false if the line was
     *         empty, the cup was empty or wrong, the player is serving a
     *         penalty, or the game is over
     */
    public boolean completeFrontOrder() {
        if (status != GameStatus.PLAYING || betweenDays || penaltySecondsLeft > 0) {
            return false;
        }
        Customer front = line.peek();
        boolean served = false;
        if (front == null) {
            message = EMPTY_MESSAGE;
        }
        else if (cup.isEmpty()) {
            message = EMPTY_CUP_MESSAGE;
        }
        else if (!front.getOrder().matches(cup)) {
            cup.clear();
            penaltySecondsLeft = WRONG_ORDER_PENALTY_SECONDS;
            message = WRONG_ORDER_MESSAGE;
        }
        else {
            line.dequeue();
            cup.clear();
            frontPatienceLeft = patienceSeconds;
            message = "";
            served = true;
        }
        notifyListeners();
        return served;
    }

    private void addArrival() {
        Customer arriving = new Customer(NAMES[random.nextInt(NAMES.length)],
            Menu.randomOrder(random));
        boolean wasEmpty = line.isEmpty();
        if (line.enqueue(arriving)) {
            if (wasEmpty) {
                frontPatienceLeft = patienceSeconds;
            }
        }
        else {
            lives--;
            message = TURNED_AWAY_MESSAGE;
            if (lives <= 0) {
                status = GameStatus.LOST;
            }
        }
    }

    /** The front customer runs out of patience: they leave and cost a life. */
    private void frontWalksOut() {
        Customer leaving = line.dequeue();
        cup.clear();
        frontPatienceLeft = patienceSeconds;
        lives--;
        message = leaving.getName() + " got tired of waiting and left: -1 life.";
        if (lives <= 0) {
            status = GameStatus.LOST;
        }
    }

    private void endDay() {
        int leftover = line.getSize();
        if (leftover > 0) {
            lives = Math.max(0, lives - leftover);
            message = leftover + (leftover == 1 ? " customer was" : " customers were")
                + " still in line at closing: -" + leftover
                + (leftover == 1 ? " life." : " lives.");
            if (lives == 0) {
                status = GameStatus.LOST;
                return;
            }
        }
        if (day == TOTAL_DAYS) {
            status = GameStatus.WON;
        }
        else {
            day++;
            secondsLeftInDay = SECONDS_PER_DAY;
            secondsSinceArrival = 0;
            currentArrivalInterval = nextArrivalInterval(day);
            // closing time: everyone goes home and the counter is wiped
            line.clear();
            cup.clear();
            frontPatienceLeft = patienceSeconds;
            penaltySecondsLeft = 0;
            betweenDays = true;
        }
    }

    /**
     * Ends the pause between days so the next day can begin. Does nothing if
     * the game is not paused between days.
     */
    public void startNextDay() {
        if (!betweenDays) {
            return;
        }
        betweenDays = false;
        notifyListeners();
    }

    /** Average gap for a day: 8, 7, 6, 5, 5, 4, 3 over the seven days. */
    private static int arrivalIntervalForDay(int day) {
        int drop = START_ARRIVAL_INTERVAL_SECONDS
            - FINAL_DAY_ARRIVAL_INTERVAL_SECONDS;
        return START_ARRIVAL_INTERVAL_SECONDS
            - Math.round((float) drop * (day - 1) / (TOTAL_DAYS - 1));
    }

    private int nextArrivalInterval(int forDay) {
        int base = arrivalIntervalForDay(forDay);
        // later, faster days vary less, so day 7 (base 3) gives 2 to 4 seconds
        int jitter = Math.min(arrivalJitter, Math.max(1, base / 3));
        if (arrivalJitter == 0) {
            return base;
        }
        int offset = random.nextInt(2 * jitter + 1) - jitter;
        return Math.max(MIN_ARRIVAL_GAP_SECONDS, base + offset);
    }

    private void notifyListeners() {
        for (GameListener listener : listeners) {
            listener.gameChanged();
        }
    }

    @Override
    public int getTotalDays() {
        return TOTAL_DAYS;
    }

    @Override
    public int getLives() {
        return lives;
    }

    @Override
    public int getDay() {
        return day;
    }

    @Override
    public int getSecondsLeftInDay() {
        return secondsLeftInDay;
    }

    @Override
    public int getQueueSize() {
        return line.getSize();
    }

    @Override
    public int getQueueCapacity() {
        return line.getCapacity();
    }

    @Override
    public Customer[] getWaitingCustomers() {
        return line.toArray();
    }

    @Override
    public GameStatus getStatus() {
        return status;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getPatienceSeconds() {
        return patienceSeconds;
    }

    @Override
    public int getFrontPatienceLeft() {
        return line.isEmpty() ? 0 : frontPatienceLeft;
    }

    @Override
    public boolean isBetweenDays() {
        return betweenDays;
    }

    @Override
    public int getPenaltySecondsLeft() {
        return penaltySecondsLeft;
    }

    @Override
    public List<String> getCup() {
        return new ArrayList<>(cup);
    }

    @Override
    public List<String> getIngredients() {
        return Menu.getIngredients();
    }

    @Override
    public List<String> getRecipeCard() {
        return Menu.getRecipeCard();
    }
}
