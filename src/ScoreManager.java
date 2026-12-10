import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public class ScoreManager {

    private static final String PREF_KEY = "slitherking_highscore";
    private final Preferences prefs;

    private int score   = 0;
    private int session = 0;
    private int allTime = 0;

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

    public void reset() { score = 0; }

    public void add(int delta) {
        score = Math.max(0, score + delta);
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

    public int getScore()    { return score;   }
    public int getSession()  { return session; }
    public int getAllTime()  { return allTime; }
}
