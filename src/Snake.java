import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Snake {

    private final ArrayList<Point> body;
    private Direction direction;
    private Direction nextDirection; 

    public Snake(int startX, int startY, Direction startDir) {
        body = new ArrayList<>();
        
        body.add(new Point(startX, startY));
        body.add(new Point(startX, startY));
        direction     = startDir;
        nextDirection = startDir;
    }

    public Snake(ArrayList<Point> body) {
        this.body = body;
    }

    
    public void requestDirection(Direction d) {
        if (d != null && !d.isOpposite(direction)) {
            nextDirection = d;
        }
    }

    
    public void move(int gridSize, boolean grow) {
        direction = nextDirection; 
        Point head = new Point(body.get(0));
        switch (direction) {
            case UP -> head.y--;
            case DOWN -> head.y++;
            case LEFT -> head.x--;
            case RIGHT -> head.x++;
        }
        
        head.x = (head.x + gridSize) % gridSize;
        head.y = (head.y + gridSize) % gridSize;
        body.add(0, head);
        if (!grow) body.remove(body.size() - 1);
    }

    
    public void shrink(int count) {
        for (int i = 0; i < count; i++) {
            if (body.size() > GameConstants.MIN_SNAKE_SIZE) {
                body.remove(body.size() - 1);
            }
        }
    }

    
    public void grow(int count) {
        Point tail = body.get(body.size() - 1);
        for (int i = 0; i < count; i++) {
            body.add(new Point(tail));
        }
    }

    public Point getHead()              { return body.get(0); }
    public List<Point> getBody()        { return body; }
    public int size()                   { return body.size(); }
    public Direction getDirection()     { return direction; }
    public Direction getNextDirection() { return nextDirection; }

    public boolean containsPoint(Point p) { return body.contains(p); }

    
    public boolean selfCollision() {
        Point head = getHead();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) return true;
        }
        return false;
    }

    
    public void reset(int startX, int startY, Direction startDir) {
        body.clear();
        body.add(new Point(startX, startY));
        body.add(new Point(startX, startY));
        direction     = startDir;
        nextDirection = startDir;
    }
}