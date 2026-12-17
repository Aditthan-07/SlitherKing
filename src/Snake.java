import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Snake {

    private static final int MAX_QUEUED_TURNS = 2;

    private final ArrayList<Point> body;
    private final Deque<Direction> turnQueue = new ArrayDeque<>(MAX_QUEUED_TURNS);
    private Direction direction;

    public Snake(int startX, int startY, Direction startDir) {
        body = new ArrayList<>();
        reset(startX, startY, startDir);
    }

    public Snake(List<Point> body) {
        if (body == null || body.isEmpty()) {
            throw new IllegalArgumentException("Snake body must contain at least one segment");
        }
        this.body = new ArrayList<>(body.size());
        for (Point p : body) {
            this.body.add(new Point(p));
        }
        this.direction = Direction.RIGHT;
        this.turnQueue.clear();
    }

    public void requestDirection(Direction d) {
        if (d == null) return;
        Direction reference = turnQueue.isEmpty() ? direction : turnQueue.peekLast();
        if (d == reference || d.isOpposite(reference)) {
            return;
        }
        if (turnQueue.size() < MAX_QUEUED_TURNS) {
            turnQueue.addLast(d);
        }
    }

    public Point peekNextHead(int gridSize) {
        Direction stepDir = turnQueue.isEmpty() ? direction : turnQueue.peekFirst();
        return stepFrom(stepDir, gridSize);
    }

    public void move(int gridSize, boolean grow) {
        Direction stepDir = turnQueue.isEmpty() ? direction : turnQueue.pollFirst();
        Point head = stepFrom(stepDir, gridSize);
        direction = stepDir;
        body.add(0, head);
        if (!grow) {
            body.remove(body.size() - 1);
        }
    }

    private Point stepFrom(Direction stepDir, int gridSize) {
        if (gridSize <= 0) {
            throw new IllegalArgumentException("gridSize must be positive");
        }
        Point head = new Point(body.get(0));
        switch (stepDir) {
            case UP -> head.y--;
            case DOWN -> head.y++;
            case LEFT -> head.x--;
            case RIGHT -> head.x++;
        }
        head.x = Math.floorMod(head.x, gridSize);
        head.y = Math.floorMod(head.y, gridSize);
        return head;
    }

    public void shrink(int count) {
        if (count <= 0) return;
        for (int i = 0; i < count; i++) {
            if (body.size() > GameConstants.MIN_SNAKE_SIZE) {
                body.remove(body.size() - 1);
            }
        }
    }

    public void grow(int count) {
        if (count <= 0 || body.isEmpty()) return;
        Point tail = body.get(body.size() - 1);
        for (int i = 0; i < count; i++) {
            body.add(new Point(tail));
        }
    }

    public Point getHead()              { return body.get(0); }
    public List<Point> getBody()        { return Collections.unmodifiableList(body); }
    public int size()                   { return body.size(); }
    public Direction getDirection()     { return direction; }
    public Direction getNextDirection() {
        return turnQueue.isEmpty() ? direction : turnQueue.peekFirst();
    }

    public boolean containsPoint(Point p) { return p != null && body.contains(p); }

    public boolean selfCollision() {
        Point head = getHead();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) return true;
        }
        return false;
    }

    public void reset(int startX, int startY, Direction startDir) {
        if (startDir == null) {
            throw new IllegalArgumentException("startDir must not be null");
        }
        body.clear();
        int dx = switch (startDir) {
            case RIGHT -> -1;
            case LEFT -> 1;
            default -> 0;
        };
        int dy = switch (startDir) {
            case DOWN -> -1;
            case UP -> 1;
            default -> 0;
        };
        for (int i = 0; i < GameConstants.MIN_SNAKE_SIZE; i++) {
            int x = Math.floorMod(startX + dx * i, GameConstants.GRID_SIZE);
            int y = Math.floorMod(startY + dy * i, GameConstants.GRID_SIZE);
            body.add(new Point(x, y));
        }
        direction = startDir;
        turnQueue.clear();
    }
}