import java.awt.Color;

public final class GameConstants {
    private GameConstants() {}

    
    public static final int GRID_SIZE       = 20;
    public static final int OBS_SIZE        = 2;
    public static final int BORDER_MARGIN   = 1;
    public static final int MIN_GAP         = 1;

    
    public static final double HEAD_SCALE   = 1.0;
    public static final double BODY_SCALE   = 0.85;
    public static final double TAIL_SCALE   = 0.70;

    
    public static final int BASE_SPEED          = 150;
    public static final int MIN_SPEED           = 50;
    public static final int SPEED_STEP          = 5;       
    public static final int SPEED_BOOST_AMOUNT  = 50;      
    public static final int SPEED_BOOST_DURATION= 5000;
    public static final int FOOD_MOVE_INTERVAL  = 5000;
    public static final int OBSTACLE_LIFETIME   = 5000;
    public static final int RESTART_DELAY       = 1000;
    public static final int SPECIAL_FOOD_MIN_SEC= 3;       
    public static final int SPECIAL_FOOD_EXTRA  = 2;       

    
    public static final int SCORE_NORMAL    = 10;
    public static final int SCORE_BONUS     = 20;
    public static final int SCORE_STAR      = 50;
    public static final int SCORE_POISON    = -20;
    public static final int SCORE_PER_LEVEL = 50;          

    
    public static final double POISON_SPAWN_CHANCE = 0.01;
    public static final double BONUS_SPAWN_CHANCE  = 0.01;
    public static final double STAR_SPAWN_CHANCE   = 0.005;

    
    public static final int START_X        = 5;
    public static final int START_Y        = 5;
    public static final int MIN_SNAKE_SIZE = 3;

    
    public static final int BASE_OBSTACLE_COUNT = 2;

    
    public static final Color BG_COLOR_1   = new Color(10, 25, 49);
    public static final Color BG_COLOR_2   = new Color(0, 120, 180);
    public static final Color BOARD_BORDER = new Color(100, 220, 255);
    public static final Color HUD_BG       = new Color(0, 0, 0, 180);
    public static final Color HUD_TEXT     = new Color(0, 200, 255);

    
    public static final Color SNAKE_HEAD_BASE  = new Color(0, 230, 100);
    public static final Color SNAKE_BODY_BASE  = new Color(0, 200, 120);
    public static final Color SNAKE_TAIL_BASE  = new Color(0, 160, 100);

    public static final Color OBS_FILL     = new Color(40,  40,  60);
    public static final Color OBS_BORDER   = new Color(80,  80, 110);

    public static final Color FOOD_FILL    = new Color(255,  80,  80);
    public static final Color FOOD_SHINE   = new Color(255, 160, 160);
    public static final Color POISON_FILL  = new Color(100, 255, 100);
    public static final Color POISON_MARK  = new Color(0,   140,   0);
    public static final Color BONUS_FILL   = new Color(0,   255, 255);
    public static final Color STAR_FILL    = new Color(255, 215,   0);

    public static final Color CTRL_BASE    = new Color(100, 100, 100, 140);
    public static final Color CTRL_KNOB    = new Color(255, 255, 255, 200);
    public static final Color PAUSE_BG     = new Color( 50,  50,  70, 200);

    public static final Color BOOST_OVERLAY= new Color(0, 255, 200, 30);

    
    public static final String FONT_NAME   = "SansSerif";
}
