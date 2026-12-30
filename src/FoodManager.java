import java.awt.Point;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class FoodManager {

    public static class FoodItem {
        public final FoodType type;
        public final Point position;

        public FoodItem(FoodType type, Point position) {
            this.type     = type;
            this.position = position;
        }
    }

    private FoodItem normalFood;
    private FoodItem bonusFood;
    private FoodItem poisonFood;
    private FoodItem starFood;

    private Timer bonusTimer;
    private Timer poisonTimer;
    private Timer starTimer;

    private boolean starSpawnedThisLevel = false;
    private final Random random;
    private final Runnable onRepaint;

    public FoodManager(Random random, Runnable onRepaint) {
        this.random    = random;
        this.onRepaint = onRepaint;
    }

    

    public void spawnNormal(Snake snake, List<Rectangle2D> obstacles) {
        Point p = findFreePoint(snake, obstacles);
        if (p != null) {
            normalFood = new FoodItem(FoodType.NORMAL, p);
        }
    }

    public void trySpawnBonus(Snake snake, List<Rectangle2D> obstacles) {
        if (bonusFood != null) return;
        Point p = (normalFood != null)
            ? findFreePointNear(normalFood.position, 5, snake, obstacles)
            : findFreePoint(snake, obstacles);
        if (p == null && normalFood != null) {
            p = findFreePoint(snake, obstacles);
        }
        if (p == null) return;
        bonusFood = new FoodItem(FoodType.BONUS, p);
        int secs = GameConstants.SPECIAL_FOOD_MIN_SEC + random.nextInt(GameConstants.SPECIAL_FOOD_EXTRA + 1);
        bonusTimer = makeExpireTimer(secs, () -> { bonusFood = null; notifyRepaint(); });
    }

    public void trySpawnPoison(Snake snake, List<Rectangle2D> obstacles) {
        if (poisonFood != null) return;
        Point p = findFreePoint(snake, obstacles);
        if (p == null) return;
        poisonFood = new FoodItem(FoodType.POISON, p);
        int secs = GameConstants.SPECIAL_FOOD_MIN_SEC + random.nextInt(GameConstants.SPECIAL_FOOD_EXTRA + 1);
        poisonTimer = makeExpireTimer(secs, () -> { poisonFood = null; notifyRepaint(); });
    }

    public void trySpawnStar(Snake snake, List<Rectangle2D> obstacles) {
        if (starFood != null || starSpawnedThisLevel) return;
        Point p = findFreePoint(snake, obstacles);
        if (p == null) return;
        starFood = new FoodItem(FoodType.STAR, p);
        starSpawnedThisLevel = true;
        int secs = GameConstants.SPECIAL_FOOD_MIN_SEC + random.nextInt(GameConstants.SPECIAL_FOOD_EXTRA + 1);
        starTimer = makeExpireTimer(secs, () -> { starFood = null; notifyRepaint(); });
    }

    public FoodType checkEaten(Point head) {
        if (head == null) return null;
        if (normalFood != null && head.equals(normalFood.position)) {
            return FoodType.NORMAL;
        }
        if (bonusFood != null && head.equals(bonusFood.position)) {
            return FoodType.BONUS;
        }
        if (poisonFood != null && head.equals(poisonFood.position)) {
            return FoodType.POISON;
        }
        if (starFood != null && head.equals(starFood.position)) {
            return FoodType.STAR;
        }
        return null;
    }

    public void consume(FoodType type) {
        if (type == null) return;
        switch (type) {
            case NORMAL -> normalFood = null;
            case BONUS -> {
                bonusFood  = null; stopTimer(bonusTimer);  bonusTimer  = null;
            }
            case POISON -> {
                poisonFood = null; stopTimer(poisonTimer); poisonTimer = null;
            }
            case STAR -> {
                starFood   = null; stopTimer(starTimer);   starTimer   = null;
            }
        }
    }

    public void resetLevelStar() { starSpawnedThisLevel = false; }

    public void stopAllTimers() {
        stopTimer(bonusTimer);
        stopTimer(poisonTimer);
        stopTimer(starTimer);
        bonusTimer = null;
        poisonTimer = null;
        starTimer = null;
    }

    /** Stops all active expiration timers and clears every food slot. */
    public void clearAll() {
        stopAllTimers();
        normalFood = null;
        bonusFood = null;
        poisonFood = null;
        starFood = null;
        bonusTimer = null;
        poisonTimer = null;
        starTimer = null;
        starSpawnedThisLevel = false;
    }

    public int activeSpecialCount() {
        int count = 0;
        if (bonusFood != null) count++;
        if (poisonFood != null) count++;
        if (starFood != null) count++;
        return count;
    }

    

    public FoodItem getNormal()  { return normalFood; }
    public FoodItem getBonus()   { return bonusFood;  }
    public FoodItem getPoison()  { return poisonFood; }
    public FoodItem getStar()    { return starFood;   }

    public boolean isOccupied(int x, int y) {
        return matches(normalFood, x, y)
            || matches(bonusFood,  x, y)
            || matches(poisonFood, x, y)
            || matches(starFood,   x, y);
    }

    

    private boolean matches(FoodItem f, int x, int y) {
        return f != null && f.position.x == x && f.position.y == y;
    }

    private Point findFreePoint(Snake snake, List<Rectangle2D> obstacles) {
        int grid = GameConstants.GRID_SIZE;
        for (int attempts = 0; attempts < 1000; attempts++) {
            int x = random.nextInt(grid);
            int y = random.nextInt(grid);
            Point p = new Point(x, y);
            if (!isBlocked(p, snake, obstacles)) {
                return p;
            }
        }
        for (int x = 0; x < grid; x++) {
            for (int y = 0; y < grid; y++) {
                Point p = new Point(x, y);
                if (!isBlocked(p, snake, obstacles)) {
                    return p;
                }
            }
        }
        return null;
    }

    private Point findFreePointNear(Point anchor, int radius,
                                    Snake snake, List<Rectangle2D> obstacles) {
        for (int attempt = 0; attempt < 40; attempt++) {
            int ox = random.nextInt(radius * 2 + 1) - radius;
            int oy = random.nextInt(radius * 2 + 1) - radius;
            int x = Math.max(0, Math.min(GameConstants.GRID_SIZE - 1, anchor.x + ox));
            int y = Math.max(0, Math.min(GameConstants.GRID_SIZE - 1, anchor.y + oy));
            Point p = new Point(x, y);
            if (!isBlocked(p, snake, obstacles)) {
                return p;
            }
        }
        return null;
    }

    private boolean isBlocked(Point p, Snake snake, List<Rectangle2D> obstacles) {
        return (snake != null && snake.containsPoint(p))
            || isOnObstacle(p.x, p.y, obstacles)
            || isOccupied(p.x, p.y);
    }

    private boolean isOnObstacle(int x, int y, List<Rectangle2D> obstacles) {
        if (obstacles == null) return false;
        for (Rectangle2D r : obstacles) if (r != null && r.contains(x, y)) return true;
        return false;
    }

    private void notifyRepaint() {
        if (onRepaint != null) {
            onRepaint.run();
        }
    }

    private Timer makeExpireTimer(int seconds, Runnable action) {
        Timer t = new Timer(seconds * 1000, e -> action.run());
        t.setRepeats(false);
        t.start();
        return t;
    }

    private void stopTimer(Timer t) { if (t != null) t.stop(); }

    

    
    public static class Rectangle2D {
        public final int x, y, w, h;
        public Rectangle2D(int x, int y, int w, int h) { this.x=x; this.y=y; this.w=w; this.h=h; }
        public boolean contains(int px, int py) { return px>=x && px<x+w && py>=y && py<y+h; }
    }
}