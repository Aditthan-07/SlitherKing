import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ObstacleManager {

    private final ArrayList<Rectangle> obstacles = new ArrayList<>();
    private final Random random;

    public ObstacleManager(Random random) {
        this.random = random;
    }

    public void generate(int level) {
        generate(level, null, null);
    }

    public void generate(int level, Snake snake, FoodManager food) {
        obstacles.clear();
        int safeLevel = Math.max(1, level);
        int count = GameConstants.BASE_OBSTACLE_COUNT + (safeLevel - 1);
        for (int i = 0; i < count; i++) {
            if (!addRandom(snake, food)) {
                break;
            }
        }
    }

    public void refresh(int level, Snake snake, FoodManager food) {
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            if (random.nextBoolean()) {
                obstacles.remove(i);
            } else {
                boolean placed = false;
                for (int attempt = 0; attempt < 40 && !placed; attempt++) {
                    Rectangle cand = candidateRect();
                    if (isValid(cand, snake, food, i)) {
                        obstacles.set(i, cand);
                        placed = true;
                    }
                }
                if (!placed) obstacles.remove(i);
            }
        }

        int safeLevel = Math.max(1, level);
        int target = GameConstants.BASE_OBSTACLE_COUNT + (safeLevel - 1);
        while (obstacles.size() < target) {
            if (!addRandom(snake, food)) {
                break;
            }
        }
    }

    public boolean isObstacle(int x, int y) {
        for (Rectangle r : obstacles) if (r.contains(x, y)) return true;
        return false;
    }

    public List<Rectangle> getObstacles() { return Collections.unmodifiableList(obstacles); }

    private boolean addRandom(Snake snake, FoodManager food) {
        for (int attempt = 0; attempt < 100; attempt++) {
            Rectangle cand = candidateRect();
            if (isValid(cand, snake, food, -1)) {
                obstacles.add(cand);
                return true;
            }
        }
        return false;
    }

    private Rectangle candidateRect() {
        int g = GameConstants.GRID_SIZE;
        int m = GameConstants.BORDER_MARGIN;
        int s = GameConstants.OBS_SIZE;
        int span = Math.max(1, g - s - 2 * m);
        int x = random.nextInt(span) + m;
        int y = random.nextInt(span) + m;
        return new Rectangle(x, y, s, s);
    }

    private boolean isValid(Rectangle cand, Snake snake, FoodManager food, int skip) {
        for (int dx = 0; dx < cand.width; dx++) {
            for (int dy = 0; dy < cand.height; dy++) {
                if (distanceFromStart(cand.x + dx, cand.y + dy) <= 3.0) {
                    return false;
                }
            }
        }

        if (snake != null) {
            for (Point p : snake.getBody()) if (cand.contains(p)) return false;
        }

        if (food != null) {
            for (int dx = 0; dx < cand.width; dx++) {
                for (int dy = 0; dy < cand.height; dy++) {
                    if (food.isOccupied(cand.x + dx, cand.y + dy)) return false;
                }
            }
        }

        int g = GameConstants.MIN_GAP;
        Rectangle expanded = new Rectangle(cand.x - g, cand.y - g,
                cand.width + 2 * g, cand.height + 2 * g);
        for (int i = 0; i < obstacles.size(); i++) {
            if (i != skip && expanded.intersects(obstacles.get(i))) return false;
        }

        return true;
    }

    private double distanceFromStart(int x, int y) {
        return Math.hypot(x - GameConstants.START_X, y - GameConstants.START_Y);
    }
}
