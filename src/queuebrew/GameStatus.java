package queuebrew;

/**
 * Where a game stands. Lives in its own file, not inside {@link GameState}, so
 * the view can read the status through {@link GameInfo} without knowing about
 * the class that implements the rules.
 */
public enum GameStatus {
    /** The game is still going. */
    PLAYING,
    /** The player survived every day with at least one life left. */
    WON,
    /** The player ran out of lives. */
    LOST
}
