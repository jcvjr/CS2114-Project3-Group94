package queuebrew;

/**
 * Read-only view of the game, which is all the view is allowed to see.
 */
public interface GameInfo {

    /**
     * @return how many days a game lasts, so the view never needs the model's
     *         constants
     */
    int getTotalDays();

    /**
     * @return lives the player has left
     */
    int getLives();

    /**
     * @return the current day, 1 to the total number of days
     */
    int getDay();

    /**
     * @return seconds left in the current day
     */
    int getSecondsLeftInDay();

    /**
     * @return how many customers are in line
     */
    int getQueueSize();

    /**
     * @return the maximum number of customers in line
     */
    int getQueueCapacity();

    /**
     * @return a copy of the waiting customers, front first
     */
    Customer[] getWaitingCustomers();

    /**
     * @return PLAYING, WON or LOST
     */
    GameStatus getStatus();

    /**
     * @return the latest message for the player, or "" if there is none
     */
    String getMessage();

    /**
     * @return seconds before the customer at the front of the line walks out,
     *         or 0 if nobody is in line
     */
    int getFrontPatienceLeft();

    /**
     * @return the full patience of a customer at the front of the line, in
     *         seconds, so the view can draw how much of it is left
     */
    int getPatienceSeconds();

    /**
     * @return true while the game is paused after a day ends, waiting to start
     *         the next one. {@link #getDay()} is then the upcoming day, so the
     *         day just finished is {@code getDay() - 1}.
     */
    boolean isBetweenDays();

    /**
     * @return seconds left in the wrong-order penalty, during which the player
     *         cannot act; 0 when there is no penalty
     */
    int getPenaltySecondsLeft();

    /**
     * @return a copy of the ingredients currently in the cup, in the order
     *         they were added
     */
    java.util.List<String> getCup();

    /**
     * @return the ingredients the player can add
     */
    java.util.List<String> getIngredients();

    /**
     * @return one line per drink showing its recipe
     */
    java.util.List<String> getRecipeCard();
}
