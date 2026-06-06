import java.util.prefs.Preferences;

public class ScoreManager {

    private static final String PREF_KEY = "slitherking_highscore";
    private final Preferences prefs = Preferences.userNodeForPackage(ScoreManager.class);

    private int score    = 0;
    private int session  = 0;  
    private int allTime;        

    public ScoreManager() {
        allTime = prefs.getInt(PREF_KEY, 0);
    }

    public void reset() { score = 0; }

    public void add(int delta) {
        score = Math.max(0, score + delta); 
    }

    
    public void recordGame() {
        if (score > session) session = score;
        if (score > allTime) {
            allTime = score;
            prefs.putInt(PREF_KEY, allTime);
        }
    }

    public int getScore()    { return score;   }
    public int getSession()  { return session; }
    public int getAllTime()  { return allTime; }
}
