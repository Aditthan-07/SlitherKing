import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/** Unit tests for Direction, Snake, and ScoreManager. */
public final class CoreLogicTest {
    private CoreLogicTest() {}

    public static int runAll() {
        testDirectionOpposites();
        testSnakeInitializationAndWrapping();
        testSnakeGrowthShrinkAndCollision();
        testSnakeInvalidInputs();
        testScoreManagerClampingAndHighScore();
        testPeekNextHeadAndGameConstants();
        testBufferedRapidCornerTurns();
        testFoodTelemetryStreaksAndLevel();
        return 8;
    }

    private static void testDirectionOpposites() {
        TestAssert.assertTrue(Direction.UP.isOpposite(Direction.DOWN), "UP opposite DOWN");
        TestAssert.assertTrue(Direction.DOWN.isOpposite(Direction.UP), "DOWN opposite UP");
        TestAssert.assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT), "LEFT opposite RIGHT");
        TestAssert.assertTrue(Direction.RIGHT.isOpposite(Direction.LEFT), "RIGHT opposite LEFT");
        TestAssert.assertFalse(Direction.UP.isOpposite(Direction.LEFT), "UP not opposite LEFT");
    }

    private static void testSnakeInitializationAndWrapping() {
        Snake snake = new Snake(5, 5, Direction.RIGHT);
        TestAssert.assertEquals(GameConstants.MIN_SNAKE_SIZE, snake.size(), "initial snake length");
        TestAssert.assertEquals(new Point(5, 5), snake.getHead(), "initial head");
        TestAssert.assertFalse(snake.selfCollision(), "initial snake must not self-collide");

        // Opposite direction turn should be ignored
        snake.requestDirection(Direction.LEFT);
        snake.move(GameConstants.GRID_SIZE, false);
        TestAssert.assertEquals(Direction.RIGHT, snake.getDirection(), "ignore reverse turn");
        TestAssert.assertEquals(new Point(6, 5), snake.getHead(), "moved right");

        // Wrap across left/top border seamlessly
        Snake edgeSnake = new Snake(0, 0, Direction.UP);
        edgeSnake.move(GameConstants.GRID_SIZE, false);
        TestAssert.assertEquals(new Point(0, GameConstants.GRID_SIZE - 1), edgeSnake.getHead(), "wrap upward across top");
    }

    private static void testSnakeGrowthShrinkAndCollision() {
        Snake snake = new Snake(5, 5, Direction.RIGHT);
        snake.move(GameConstants.GRID_SIZE, true);
        snake.move(GameConstants.GRID_SIZE, true);
        TestAssert.assertEquals(GameConstants.MIN_SNAKE_SIZE + 2, snake.size(), "snake grew by 2");

        // Shrinking never drops below MIN_SNAKE_SIZE
        snake.shrink(10);
        TestAssert.assertEquals(GameConstants.MIN_SNAKE_SIZE, snake.size(), "shrink floor is MIN_SNAKE_SIZE");

        // Self-collision detection
        List<Point> loop = new ArrayList<>();
        loop.add(new Point(4, 4));
        loop.add(new Point(4, 5));
        loop.add(new Point(4, 4));
        Snake colliding = new Snake(loop);
        TestAssert.assertTrue(colliding.selfCollision(), "detects head hitting body segment");
    }

    private static void testSnakeInvalidInputs() {
        Snake snake = new Snake(5, 5, Direction.RIGHT);
        TestAssert.assertThrows(IllegalArgumentException.class, () -> snake.move(0, false), "non-positive gridSize");
        TestAssert.assertThrows(IllegalArgumentException.class, () -> new Snake(new ArrayList<>()), "empty body rejected");
        TestAssert.assertFalse(snake.containsPoint(null), "null point safely returns false");
    }

    private static void testScoreManagerClampingAndHighScore() {
        ScoreManager sm = new ScoreManager(null);
        sm.add(-50);
        TestAssert.assertEquals(0, sm.getScore(), "score never drops below 0");

        sm.add(30);
        sm.recordGame();
        TestAssert.assertEquals(30, sm.getSession(), "session tracks peak score");
        TestAssert.assertEquals(30, sm.getAllTime(), "allTime updates even without Preferences backing");

        sm.reset();
        sm.add(10);
        sm.recordGame();
        TestAssert.assertEquals(30, sm.getSession(), "session keeps previous higher game");
        TestAssert.assertEquals(30, sm.getAllTime(), "allTime keeps previous higher game");
    }

    private static void testPeekNextHeadAndGameConstants() {
        Snake snake = new Snake(GameConstants.GRID_SIZE - 1, 0, Direction.RIGHT);
        Point peeked = snake.peekNextHead(GameConstants.GRID_SIZE);
        TestAssert.assertEquals(new Point(0, 0), peeked, "peekNextHead wraps horizontally without mutating");
        TestAssert.assertEquals(new Point(GameConstants.GRID_SIZE - 1, 0), snake.getHead(), "peekNextHead leaves head unchanged");

        TestAssert.assertTrue(GameConstants.GRID_SIZE > GameConstants.OBS_SIZE + 2 * GameConstants.BORDER_MARGIN, "valid board space");
        TestAssert.assertTrue(GameConstants.BASE_SPEED >= GameConstants.MIN_SPEED && GameConstants.MIN_SPEED > 0, "valid speed bounds");
        TestAssert.assertTrue(GameConstants.START_X >= 0 && GameConstants.START_X < GameConstants.GRID_SIZE, "START_X in bounds");
        TestAssert.assertTrue(GameConstants.START_Y >= 0 && GameConstants.START_Y < GameConstants.GRID_SIZE, "START_Y in bounds");
    }

    private static void testBufferedRapidCornerTurns() {
        Snake snake = new Snake(5, 5, Direction.RIGHT);
        // Rapidly queue UP then LEFT within one tick: neither must be dropped or reverse illegally.
        snake.requestDirection(Direction.UP);
        snake.requestDirection(Direction.LEFT);
        snake.requestDirection(Direction.DOWN); // exceeds 2-step queue capacity; ignored safely

        snake.move(GameConstants.GRID_SIZE, false);
        TestAssert.assertEquals(Direction.UP, snake.getDirection(), "first queued turn executes");
        TestAssert.assertEquals(new Point(5, 4), snake.getHead(), "moved up to (5, 4)");

        snake.move(GameConstants.GRID_SIZE, false);
        TestAssert.assertEquals(Direction.LEFT, snake.getDirection(), "second queued turn executes cleanly");
        TestAssert.assertEquals(new Point(4, 4), snake.getHead(), "moved left to (4, 4)");
    }

    private static void testFoodTelemetryStreaksAndLevel() {
        ScoreManager sm = new ScoreManager(null);
        sm.recordFoodConsumed(FoodType.NORMAL);
        sm.recordFoodConsumed(FoodType.BONUS);
        sm.recordFoodConsumed(FoodType.STAR);
        TestAssert.assertEquals(3, sm.getTotalFoodEaten(), "tracks safe food total");
        TestAssert.assertEquals(3, sm.getCurrentStreak(), "tracks active streak");
        TestAssert.assertEquals(3, sm.getMaxStreak(), "updates max streak");

        sm.recordFoodConsumed(FoodType.POISON);
        TestAssert.assertEquals(0, sm.getCurrentStreak(), "poison resets active streak");
        TestAssert.assertEquals(3, sm.getMaxStreak(), "max streak preserved");
        TestAssert.assertEquals(1, sm.getPoisonEaten(), "poison counter incremented");

        sm.add(GameConstants.SCORE_PER_LEVEL * 2);
        TestAssert.assertEquals(3, sm.calculateLevel(), "level increments every SCORE_PER_LEVEL points");
        sm.add(Integer.MAX_VALUE);
        TestAssert.assertEquals(Integer.MAX_VALUE, sm.getScore(), "score clamps safely at Integer.MAX_VALUE");
        sm.reset();
        TestAssert.assertEquals(0, sm.getTotalFoodEaten(), "reset clears food telemetry");
        TestAssert.assertEquals(0, sm.getMaxStreak(), "reset clears max streak");
    }
}
