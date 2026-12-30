import java.awt.Point;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Unit tests for FoodManager and ObstacleManager. */
public final class ManagersTest {
    private ManagersTest() {}

    public static int runAll() {
        testFoodSpawnAndAvoidsSnakeAndObstacles();
        testFoodBonusWithoutNormalAndConsumeLifecycle();
        testObstacleGenerationAndStartSafeZone();
        testObstacleRefreshBoundedOnExtremeLevel();
        testDifficultyScalingBounds();
        testFoodManagerClearAllAndSpecialCount();
        testBonusFallbackAndNullObstacleGuard();
        return 7;
    }

    private static void testFoodSpawnAndAvoidsSnakeAndObstacles() {
        FoodManager fm = new FoodManager(new Random(7L), null);
        Snake snake = new Snake(GameConstants.START_X, GameConstants.START_Y, Direction.RIGHT);
        List<FoodManager.Rectangle2D> obs = Collections.singletonList(new FoodManager.Rectangle2D(10, 10, 2, 2));

        for (int i = 0; i < 30; i++) {
            fm.spawnNormal(snake, obs);
            FoodManager.FoodItem item = fm.getNormal();
            TestAssert.assertNotNull(item, "normal food spawned");
            TestAssert.assertFalse(snake.containsPoint(item.position), "food does not overlap snake");
            TestAssert.assertFalse(obs.get(0).contains(item.position.x, item.position.y), "food does not overlap obstacle");
            TestAssert.assertTrue(
                item.position.x >= 0 && item.position.x < GameConstants.GRID_SIZE
                    && item.position.y >= 0 && item.position.y < GameConstants.GRID_SIZE,
                "food coordinates inside board"
            );
        }
    }

    private static void testFoodBonusWithoutNormalAndConsumeLifecycle() {
        FoodManager fm = new FoodManager(new Random(42L), null);
        Snake snake = new Snake(5, 5, Direction.RIGHT);
        try {
            // Bonus spawn when normalFood is null must fall back cleanly instead of NPE
            fm.trySpawnBonus(snake, Collections.emptyList());
            FoodManager.FoodItem bonus = fm.getBonus();
            TestAssert.assertNotNull(bonus, "bonus spawned even when normal food is null");
            TestAssert.assertEquals(FoodType.BONUS, fm.checkEaten(bonus.position), "checkEaten matches BONUS");
            fm.consume(FoodType.BONUS);
            TestAssert.assertNull(fm.getBonus(), "bonus cleared after consume");
            TestAssert.assertNull(fm.checkEaten(null), "checkEaten(null) safely returns null");
        } finally {
            fm.stopAllTimers();
        }
    }

    private static void testObstacleGenerationAndStartSafeZone() {
        ObstacleManager om = new ObstacleManager(new Random(11L));
        Snake snake = new Snake(GameConstants.START_X, GameConstants.START_Y, Direction.RIGHT);
        om.generate(3, snake, null);

        List<Rectangle> rects = om.getObstacles();
        TestAssert.assertEquals(GameConstants.BASE_OBSTACLE_COUNT + 2, rects.size(), "expected obstacle count for level 3");
        for (Rectangle r : rects) {
            for (Point p : snake.getBody()) {
                TestAssert.assertFalse(r.contains(p), "obstacle never overlaps snake");
            }
            for (int dx = 0; dx < r.width; dx++) {
                for (int dy = 0; dy < r.height; dy++) {
                    double dist = Math.hypot((r.x + dx) - GameConstants.START_X, (r.y + dy) - GameConstants.START_Y);
                    TestAssert.assertTrue(dist > 3.0, "obstacle keeps safe margin from start cell");
                }
            }
        }
    }

    private static void testObstacleRefreshBoundedOnExtremeLevel() {
        ObstacleManager om = new ObstacleManager(new Random(99L));
        Snake snake = new Snake(GameConstants.START_X, GameConstants.START_Y, Direction.RIGHT);
        FoodManager fm = new FoodManager(new Random(99L), null);
        fm.spawnNormal(snake, Collections.emptyList());

        // Extreme level exceeds physical grid capacity; refresh must terminate rather than infinite-loop.
        om.generate(250, snake, fm);
        om.refresh(250, snake, fm);
        TestAssert.assertTrue(om.getObstacles().size() > 0, "places feasible obstacles without hanging");
    }

    private static void testDifficultyScalingBounds() {
        TestAssert.assertTrue(
            Difficulty.CASUAL.getBaseSpeedMs() > Difficulty.CLASSIC.getBaseSpeedMs()
                && Difficulty.CLASSIC.getBaseSpeedMs() > Difficulty.BLITZ.getBaseSpeedMs(),
            "difficulty presets strictly ordered by tick speed"
        );
        TestAssert.assertEquals(Difficulty.BLITZ.getMinSpeedMs(), Difficulty.BLITZ.tickDelayForLevel(500), "tick delay floors at preset minimum");
        TestAssert.assertEquals(GameConstants.BASE_OBSTACLE_COUNT + 1, Difficulty.BLITZ.obstacleCountForLevel(1), "BLITZ adds extra obstacle");
    }

    private static void testFoodManagerClearAllAndSpecialCount() {
        FoodManager fm = new FoodManager(new Random(77L), null);
        Snake snake = new Snake(5, 5, Direction.RIGHT);
        fm.spawnNormal(snake, Collections.emptyList());
        fm.trySpawnBonus(snake, Collections.emptyList());
        fm.trySpawnPoison(snake, Collections.emptyList());
        TestAssert.assertEquals(2, fm.activeSpecialCount(), "counts active special items");

        fm.clearAll();
        TestAssert.assertNull(fm.getNormal(), "normal cleared");
        TestAssert.assertNull(fm.getBonus(), "bonus cleared");
        TestAssert.assertNull(fm.getPoison(), "poison cleared");
        TestAssert.assertEquals(0, fm.activeSpecialCount(), "special count resets to 0");
    }

    private static void testBonusFallbackAndNullObstacleGuard() {
        FoodManager fm = new FoodManager(new Random(5L), null);
        Snake snake = new Snake(15, 15, Direction.RIGHT);
        try {
            // Normal food near (1,1); surround the entire 11x11 near-radius neighborhood (0..6, 0..6) except (1,1).
            fm.spawnNormal(snake, Collections.singletonList(new FoodManager.Rectangle2D(0, 0, GameConstants.GRID_SIZE, GameConstants.GRID_SIZE)));
            // Spawn normal at top-left safely without blocking whole grid, then block radius around normalFood.
            fm.clearAll();
            List<FoodManager.Rectangle2D> openBoard = Collections.singletonList(new FoodManager.Rectangle2D(2, 2, 1, 1));
            fm.spawnNormal(snake, openBoard);
            FoodManager.FoodItem norm = fm.getNormal();
            TestAssert.assertNotNull(norm, "normal food placed");

            int rx = Math.max(0, norm.position.x - 5);
            int ry = Math.max(0, norm.position.y - 5);
            int rw = Math.min(GameConstants.GRID_SIZE - rx, 11);
            int rh = Math.min(GameConstants.GRID_SIZE - ry, 11);
            List<FoodManager.Rectangle2D> crowded = java.util.Arrays.asList(
                null,
                new FoodManager.Rectangle2D(rx, ry, rw, rh)
            );
            fm.trySpawnBonus(snake, crowded);
            TestAssert.assertNotNull(fm.getBonus(), "bonus falls back to global free cell when local radius is blocked");
            TestAssert.assertFalse(crowded.get(1).contains(fm.getBonus().position.x, fm.getBonus().position.y), "bonus avoids blocked radius");
        } finally {
            fm.stopAllTimers();
        }
    }
}
