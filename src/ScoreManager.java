import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public class ScoreManager {

    private static final String PREF_KEY = "slitherking_highscore";
    private final Preferences prefs;

    private int score   = 0;
    private int session = 0;
    private int allTime = 0;
    private int totalFoodEaten = 0;
    private int bonusEaten     = 0;
    private int starsCollected = 0;
    private int poisonEaten    = 0;
    private int currentStreak  = 0;
    private int maxStreak      = 0;

    public ScoreManager() {
        this(defaultPrefs());
    }

    public ScoreManager(Preferences prefs) {
        this.prefs = prefs;
        if (prefs != null) {
            try {
                allTime = Math.max(0, prefs.getInt(PREF_KEY, 0));
            } catch (RuntimeException ignored) {
                allTime = 0;
            }
        }
    }

    private static Preferences defaultPrefs() {
        try {
            return Preferences.userNodeForPackage(ScoreManager.class);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public void reset() {
        score = 0;
        totalFoodEaten = 0;
        bonusEaten = 0;
        starsCollected = 0;
        poisonEaten = 0;
        currentStreak = 0;
        maxStreak = 0;
    }

    public void add(int delta) {
        long updated = (long) score + delta;
        if (updated <= 0L) {
            score = 0;
        } else if (updated >= Integer.MAX_VALUE) {
            score = Integer.MAX_VALUE;
        } else {
            score = (int) updated;
        }
    }

    /** Records consumed food telemetry and updates safe streak counters. */
    public void recordFoodConsumed(FoodType type) {
        if (type == null) return;
        switch (type) {
            case NORMAL -> {
                totalFoodEaten++;
                currentStreak++;
            }
            case BONUS -> {
                totalFoodEaten++;
                bonusEaten++;
                currentStreak++;
            }
            case STAR -> {
                totalFoodEaten++;
                starsCollected++;
                currentStreak++;
            }
            case POISON -> {
                poisonEaten++;
                currentStreak = 0;
            }
        }
        if (currentStreak > maxStreak) {
            maxStreak = currentStreak;
        }
    }

    public int calculateLevel() {
        return Math.max(1, 1 + (score / GameConstants.SCORE_PER_LEVEL));
    }

    public void recordGame() {
        if (score > session) session = score;
        if (score > allTime) {
            allTime = score;
            if (prefs != null) {
                try {
                    prefs.putInt(PREF_KEY, allTime);
                    prefs.flush();
                } catch (BackingStoreException | RuntimeException ignored) {
                    // Keep in-memory high score even if backing preferences store is unavailable.
                }
            }
        }
    }

    public int getScore()          { return score;          }
    public int getSession()        { return session;        }
    public int getAllTime()        { return allTime;        }
    public int getTotalFoodEaten() { return totalFoodEaten; }
    public int getBonusEaten()     { return bonusEaten;     }
    public int getStarsCollected() { return starsCollected; }
    public int getPoisonEaten()    { return poisonEaten;    }
    public int getCurrentStreak()  { return currentStreak;  }
    public int getMaxStreak()      { return maxStreak;      }
}
