/** Gameplay speed and obstacle scaling presets for SlitherKing. */
public enum Difficulty {
    CASUAL("Casual", 175, 70, 4, 0),
    CLASSIC("Classic", GameConstants.BASE_SPEED, GameConstants.MIN_SPEED, GameConstants.SPEED_STEP, 0),
    BLITZ("Blitz", 120, 42, 6, 1);

    private final String label;
    private final int baseSpeedMs;
    private final int minSpeedMs;
    private final int speedStepMs;
    private final int extraObstacles;

    Difficulty(String label, int baseSpeedMs, int minSpeedMs, int speedStepMs, int extraObstacles) {
        this.label = label;
        this.baseSpeedMs = baseSpeedMs;
        this.minSpeedMs = minSpeedMs;
        this.speedStepMs = speedStepMs;
        this.extraObstacles = extraObstacles;
    }

    public String getLabel() {
        return label;
    }

    public int getBaseSpeedMs() {
        return baseSpeedMs;
    }

    public int getMinSpeedMs() {
        return minSpeedMs;
    }

    public int tickDelayForLevel(int level) {
        int safeLevel = Math.max(1, level);
        return Math.max(minSpeedMs, baseSpeedMs - (safeLevel - 1) * speedStepMs);
    }

    public int obstacleCountForLevel(int level) {
        int safeLevel = Math.max(1, level);
        return GameConstants.BASE_OBSTACLE_COUNT + extraObstacles + (safeLevel - 1);
    }
}
