import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener {

    
    private enum GameState { TITLE, PLAYING, PAUSED, GAME_OVER }

    private GameState state = GameState.TITLE;
    private Snake snake;
    private FoodManager food;
    private final ObstacleManager obstacles;
    private final ScoreManager scores;
    private final Random random;

    private Difficulty difficulty = Difficulty.CLASSIC;
    private int level       = 1;
    private int speed       = GameConstants.BASE_SPEED;
    private int baseSpeed   = GameConstants.BASE_SPEED;
    private boolean isSpeedBoostActive = false;

    
    private Timer gameTimer;
    private Timer foodMoveTimer;
    private Timer obstacleTimer;
    private Timer restartTimer;
    private Timer speedBoostTimer;

    
    private int tileSize;
    private int boardSize;
    private int offsetX;
    private int offsetY;

    
    
    private Rectangle leftJoyBase;        
    private Point     leftJoyKnob;
    private Rectangle rightJoyBase;       
    private Point     rightJoyKnob;
    private boolean   isDraggingLeft  = false;
    private boolean   isDraggingRight = false;
    private Point     touchStart;
    private Rectangle pauseButton;
    private Rectangle restartButton;
    private boolean   showRestart = false;

    
    private Rectangle playButton;

    

   public GamePanel() {
        setBackground(GameConstants.BG_COLOR_1);
        setFocusable(true);

        random    = new Random();
        scores    = new ScoreManager();
        obstacles = new ObstacleManager(random);
        food = new FoodManager(random, () -> repaint());
        
        SwingUtilities.invokeLater(this::initializeListeners);
    }

    private void initializeListeners() {
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) { handleDrag(e.getPoint()); }
        });
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { onResize(); }
        });
    }

    

    private void onResize() {
        updateLayout();
        repaint();
    }

    private void updateLayout() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        tileSize  = Math.min(w, h) / GameConstants.GRID_SIZE;
        boardSize = tileSize * GameConstants.GRID_SIZE;
        offsetX   = (w - boardSize) / 2;
        offsetY   = (h - boardSize) / 2;

        int jSize   = Math.max(60, Math.min(boardSize / 5, 110)); 
        int jY      = offsetY + boardSize + Math.max(8, (h - offsetY - boardSize - jSize) / 2);
        jY          = Math.min(jY, h - jSize - 6);                

        int leftCX  = offsetX / 2;                               
        int rightCX = offsetX + boardSize + offsetX / 2;          

        if (offsetX < jSize + 16) {
            leftCX  = offsetX + boardSize / 4;
            rightCX = offsetX + boardSize * 3 / 4;
        }

        int lx = leftCX  - jSize / 2;
        int rx = rightCX - jSize / 2;

        leftJoyBase  = new Rectangle(Math.max(4, lx), jY, jSize, jSize);
        leftJoyKnob  = centreOf(leftJoyBase);
        rightJoyBase = new Rectangle(Math.min(w - jSize - 4, rx), jY, jSize, jSize);
        rightJoyKnob = centreOf(rightJoyBase);

        
        int btnW = Math.max(70, tileSize * 3);
        int btnH = Math.max(30, tileSize);
        pauseButton = new Rectangle(w - btnW - 8, 8, btnW, btnH);

        
        restartButton = new Rectangle((w - 160) / 2, h / 2 + tileSize * 2 + 60, 160, 50);

        
        playButton = new Rectangle((w - 180) / 2, h / 2 + tileSize, 180, 55);
    }

    

    private void startGame() {
        level     = 1;
        baseSpeed = difficulty.tickDelayForLevel(level);
        speed     = baseSpeed;
        showRestart       = false;
        isSpeedBoostActive= false;
        state     = GameState.PLAYING;

        snake     = new Snake(GameConstants.START_X, GameConstants.START_Y, Direction.RIGHT);
        scores.reset();

        obstacles.generate(level, snake, null);

        food.clearAll();
        food = new FoodManager(random, this::repaint);
        food.spawnNormal(snake, toRect2D(obstacles.getObstacles()));

        stopAllTimers();
        gameTimer = new Timer(speed, this);
        gameTimer.start();

        foodMoveTimer = new Timer(GameConstants.FOOD_MOVE_INTERVAL, e -> {
            if (state == GameState.PLAYING) { food.spawnNormal(snake, toRect2D(obstacles.getObstacles())); repaint(); }
        });
        foodMoveTimer.start();

        obstacleTimer = new Timer(GameConstants.OBSTACLE_LIFETIME, e -> {
            if (state == GameState.PLAYING) { obstacles.refresh(level, snake, food); repaint(); }
        });
        obstacleTimer.start();

        updateLayout();
        requestFocusInWindow();
        repaint();
    }

    private void endGame() {
        state = GameState.GAME_OVER;
        stopAllTimers();
        scores.recordGame();

        restartTimer = new Timer(GameConstants.RESTART_DELAY, e -> {
            showRestart = true;
            repaint();
        });
        restartTimer.setRepeats(false);
        restartTimer.start();
        repaint();
    }

    private void stopAllTimers() {
        stop(gameTimer);
        stop(foodMoveTimer);
        stop(obstacleTimer);
        stop(restartTimer);
        stop(speedBoostTimer);
        
        if (food != null) food.stopAllTimers();
    }

    private static void stop(Timer t) { if (t != null) t.stop(); }

    

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == speedBoostTimer) {
            speed = baseSpeed;
            if (gameTimer != null) {
                gameTimer.setDelay(speed);
            }
            isSpeedBoostActive = false;
            repaint();
            return;
        }
        if (src == restartTimer) {
            showRestart = true;
            repaint();
            return;
        }

        if (src != gameTimer || state != GameState.PLAYING) return;

        Point nextHead = snake.peekNextHead(GameConstants.GRID_SIZE);
        FoodType aboutToEat = food.checkEaten(nextHead);
        boolean growNow = (aboutToEat == FoodType.NORMAL || aboutToEat == FoodType.BONUS || aboutToEat == FoodType.STAR);

        snake.move(GameConstants.GRID_SIZE, growNow);

        checkCollision();
        if (state == GameState.GAME_OVER) return;

        handleEating(aboutToEat);

        List<FoodManager.Rectangle2D> obs2d = toRect2D(obstacles.getObstacles());
        if (food.getPoison() == null && random.nextDouble() < GameConstants.POISON_SPAWN_CHANCE)
            food.trySpawnPoison(snake, obs2d);
        if (food.getBonus() == null && random.nextDouble() < GameConstants.BONUS_SPAWN_CHANCE)
            food.trySpawnBonus(snake, obs2d);
        if (food.getStar() == null && random.nextDouble() < GameConstants.STAR_SPAWN_CHANCE)
            food.trySpawnStar(snake, obs2d);

        if (scores.calculateLevel() > level) {
            level = scores.calculateLevel();
            food.resetLevelStar();
            baseSpeed = difficulty.tickDelayForLevel(level);
            if (!isSpeedBoostActive) {
                speed = baseSpeed;
                gameTimer.setDelay(speed);
            }
            obstacles.generate(level, snake, food);
        }

        repaint();
    }

    
    private void checkCollision() {
        if (snake.selfCollision()) { endGame(); return; }
        for (Point p : snake.getBody()) {
            if (obstacles.isObstacle(p.x, p.y)) { endGame(); return; }
        }
    }

    private void handleEating(FoodType eaten) {
        if (eaten == null) return;
        scores.recordFoodConsumed(eaten);
        List<FoodManager.Rectangle2D> obs2d = toRect2D(obstacles.getObstacles());
        switch (eaten) {
            case NORMAL -> {
                scores.add(GameConstants.SCORE_NORMAL);
                food.consume(FoodType.NORMAL);
                food.spawnNormal(snake, obs2d);
            }
            case BONUS -> {
                scores.add(GameConstants.SCORE_BONUS);
                food.consume(FoodType.BONUS);
                activateSpeedBoost();
            }
            case POISON -> {
                scores.add(GameConstants.SCORE_POISON); 
                food.consume(FoodType.POISON);
                snake.shrink(2);
                if (scores.getScore() == 0 && snake.size() <= GameConstants.MIN_SNAKE_SIZE) endGame();
            }
            case STAR -> {
                scores.add(GameConstants.SCORE_STAR);
                food.consume(FoodType.STAR);
                
                snake.shrink(snake.size() - GameConstants.MIN_SNAKE_SIZE);
            }
        }
    }

    private void activateSpeedBoost() {
        stop(speedBoostTimer);
        speed = Math.max(difficulty.getMinSpeedMs(), baseSpeed - GameConstants.SPEED_BOOST_AMOUNT);
        gameTimer.setDelay(speed);
        isSpeedBoostActive = true;
        speedBoostTimer = new Timer(GameConstants.SPEED_BOOST_DURATION, this);
        speedBoostTimer.setRepeats(false);
        speedBoostTimer.start();
    }

    

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (scores == null || random == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        updateLayout();
        drawBackground(g2);

        switch (state) {
            case TITLE -> drawTitle(g2);
            case PLAYING -> drawGame(g2);
            case PAUSED -> {
                drawGame(g2); drawPauseOverlay(g2);
            }
            case GAME_OVER -> drawGameOver(g2);
        }
    }

    private void drawBackground(Graphics2D g2) {
        GradientPaint grad = new GradientPaint(
            0, 0, GameConstants.BG_COLOR_1,
            getWidth(), getHeight(), GameConstants.BG_COLOR_2, false);
        g2.setPaint(grad);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    private void drawBoardBorder(Graphics2D g2) {
        g2.setColor(GameConstants.BOARD_BORDER);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(offsetX - 3, offsetY - 3, boardSize + 6, boardSize + 6, 16, 16);
        g2.setStroke(new BasicStroke(1));
    }

    private void drawGame(Graphics2D g2) {
        drawBoardBorder(g2);
        drawObstacles(g2);
        drawFood(g2);
        drawSnake(g2);
        drawHUD(g2);
        drawSplitJoysticks(g2);
        drawPauseButton(g2);

        if (isSpeedBoostActive) {
            g2.setColor(GameConstants.BOOST_OVERLAY);
            g2.fillRect(offsetX, offsetY, boardSize, boardSize);
        }
    }

    private void drawObstacles(Graphics2D g2) {
        for (Rectangle r : obstacles.getObstacles()) {
            int x = offsetX + r.x * tileSize;
            int y = offsetY + r.y * tileSize;
            int w = GameConstants.OBS_SIZE * tileSize;
            int h = GameConstants.OBS_SIZE * tileSize;
            g2.setColor(GameConstants.OBS_FILL);
            g2.fillRoundRect(x, y, w, h, 8, 8);
            g2.setColor(GameConstants.OBS_BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, w, h, 8, 8);
            g2.setStroke(new BasicStroke(1));
        }
    }

    private void drawSnake(Graphics2D g2) {
        List<Point> body = snake.getBody();
        for (int i = body.size() - 1; i >= 0; i--) {
            Point p = body.get(i);
            int px = offsetX + p.x * tileSize;
            int py = offsetY + p.y * tileSize;

            double scale = (i == 0) ? GameConstants.HEAD_SCALE
                         : (i == body.size() - 1) ? GameConstants.TAIL_SCALE
                         : GameConstants.BODY_SCALE;
            int seg = (int)(tileSize * scale);
            int off = (tileSize - seg) / 2;

            
            Color base  = (i == 0)                ? GameConstants.SNAKE_HEAD_BASE
                        : (i == body.size() - 1)  ? GameConstants.SNAKE_TAIL_BASE
                        : GameConstants.SNAKE_BODY_BASE;
            Color light = base.brighter();
            Color dark  = base.darker();

            GradientPaint gp = new GradientPaint(
                px + off, py + off, light,
                px + off + seg, py + off + seg, dark);
            g2.setPaint(gp);

            int arc = (i == 0) ? seg / 3 : seg / 4;
            g2.fillRoundRect(px + off, py + off, seg, seg, arc, arc);

            g2.setColor(dark);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(px + off, py + off, seg, seg, arc, arc);
            g2.setStroke(new BasicStroke(1));

            if (i == 0) drawEyes(g2, px + off, py + off, seg);
        }
    }

    private void drawEyes(Graphics2D g2, int x, int y, int seg) {
        int eyeSize = Math.max(3, seg / 6);
        int eyeOff  = seg / 4;
        int ex1 = x + eyeOff;
        int ex2 = x + seg - eyeOff - eyeSize;
        

        
        Direction d = snake.getDirection();
        if (d == Direction.LEFT || d == Direction.RIGHT) {
            int eyeX = (d == Direction.RIGHT) ? x + seg - eyeOff - eyeSize : x + eyeOff;
            int ey1 = y + eyeOff;
            int ey2 = y + seg - eyeOff - eyeSize;
            drawEye(g2, eyeX, ey1, eyeSize);
            drawEye(g2, eyeX, ey2, eyeSize);
        } else {
            int eyeY = (d == Direction.DOWN) ? y + seg - eyeOff - eyeSize : y + eyeOff;
            drawEye(g2, ex1, eyeY, eyeSize);
            drawEye(g2, ex2, eyeY, eyeSize);
        }
    }

    private void drawEye(Graphics2D g2, int x, int y, int size) {
        g2.setColor(Color.WHITE);
        g2.fillOval(x, y, size, size);
        g2.setColor(Color.BLACK);
        g2.fillOval(x + size / 4, y + size / 4, size / 2, size / 2);
    }

    private void drawFood(Graphics2D g2) {
        int fs  = (int)(tileSize * 0.8);
        int fOff = (tileSize - fs) / 2;

        FoodManager.FoodItem normal = food.getNormal();
        if (normal != null) {
            int x = offsetX + normal.position.x * tileSize + fOff;
            int y = offsetY + normal.position.y * tileSize + fOff;
            g2.setColor(GameConstants.FOOD_FILL);
            g2.fillOval(x, y, fs, fs);
            g2.setColor(GameConstants.FOOD_SHINE);
            g2.fillOval(x + fs / 4, y + fs / 4, fs / 2, fs / 2);
        }

        FoodManager.FoodItem poison = food.getPoison();
        if (poison != null) {
            int x = offsetX + poison.position.x * tileSize + fOff;
            int y = offsetY + poison.position.y * tileSize + fOff;
            g2.setColor(GameConstants.POISON_FILL);
            g2.fillOval(x, y, fs, fs);
            g2.setColor(GameConstants.POISON_MARK);
            g2.setStroke(new BasicStroke(3));
            g2.drawLine(x + fs / 3, y + fs / 3, x + 2 * fs / 3, y + 2 * fs / 3);
            g2.drawLine(x + 2 * fs / 3, y + fs / 3, x + fs / 3, y + 2 * fs / 3);
            g2.setStroke(new BasicStroke(1));
        }

        FoodManager.FoodItem bonus = food.getBonus();
        if (bonus != null) {
            int x = offsetX + bonus.position.x * tileSize + fOff;
            int y = offsetY + bonus.position.y * tileSize + fOff;
            g2.setColor(GameConstants.BONUS_FILL);
            g2.fillOval(x, y, fs, fs);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, fs / 2));
            FontMetrics fm = g2.getFontMetrics();
            String txt = "★";
            g2.drawString(txt, x + (fs - fm.stringWidth(txt)) / 2,
                          y + fs / 2 + fm.getAscent() / 2 - 2);
        }

        FoodManager.FoodItem star = food.getStar();
        if (star != null) {
            int cx = offsetX + star.position.x * tileSize + tileSize / 2;
            int cy = offsetY + star.position.y * tileSize + tileSize / 2;
            g2.setColor(GameConstants.STAR_FILL);
            drawStar(g2, cx, cy, fs / 2, fs / 4, 5);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, fs / 3));
            String pts = "+" + GameConstants.SCORE_STAR;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(pts, cx - fm.stringWidth(pts) / 2, cy + fs / 2 + fm.getAscent());
        }
    }

    private void drawStar(Graphics2D g2, int cx, int cy, int outer, int inner, int pts) {
        double angle = Math.PI / pts;
        int[] xs = new int[pts * 2];
        int[] ys = new int[pts * 2];
        for (int i = 0; i < pts * 2; i++) {
            int r = (i % 2 == 0) ? outer : inner;
            xs[i] = (int)(cx + Math.cos(i * angle - Math.PI / 2) * r);
            ys[i] = (int)(cy + Math.sin(i * angle - Math.PI / 2) * r);
        }
        g2.fillPolygon(xs, ys, pts * 2);
    }

    private void drawHUD(Graphics2D g2) {
        
        String hud = "Score: " + scores.getScore() + "   Lv " + level + " [" + difficulty.getLabel() + "]";
        if (scores.getCurrentStreak() >= 3) hud += "  x" + scores.getCurrentStreak();
        if (isSpeedBoostActive) hud += "  ⚡ BOOST";
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        int padX = 14, padY = 10;
        int bw = fm.stringWidth(hud) + padX * 2;
        g2.setColor(GameConstants.HUD_BG);
        g2.fillRoundRect(8, 8, bw, 38, 12, 12);
        g2.setColor(GameConstants.HUD_TEXT);
        g2.drawString(hud, 8 + padX, 8 + padY + fm.getAscent());

        
        String best = "Best: " + scores.getAllTime();
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, 18));
        fm = g2.getFontMetrics();
        int bx = getWidth() - fm.stringWidth(best) - pauseButton.width - 20;
        g2.setColor(new Color(0, 220, 255, 220));
        g2.drawString(best, bx, 8 + fm.getAscent() + 4);
    }

    private void drawSplitJoysticks(Graphics2D g2) {
        drawOneJoystick(g2, leftJoyBase,  leftJoyKnob,  true);
        drawOneJoystick(g2, rightJoyBase, rightJoyKnob, false);
    }

    private void drawOneJoystick(Graphics2D g2, Rectangle base, Point knob, boolean vertical) {
        if (base == null || knob == null) return;

        int bx = base.x, by = base.y, bw = base.width, bh = base.height;
        int cx = bx + bw / 2;
        int cy = by + bh / 2;

        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(bx + 4, by + 4, bw, bh, 18, 18);

        GradientPaint basePaint = new GradientPaint(
            bx, by,       new Color(55, 60, 75),
            bx, by + bh,  new Color(28, 30, 40));
        g2.setPaint(basePaint);
        g2.fillRoundRect(bx, by, bw, bh, 18, 18);

        g2.setColor(new Color(255, 255, 255, 35));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(bx + 2, by + 2, bw - 4, bh / 2, 14, 14);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(new Color(255, 255, 255, 25));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(bx, by, bw, bh, 18, 18);
        g2.setStroke(new BasicStroke(1));

        int kx = knob.x;
        int ky = knob.y;

        int shaftW  = Math.max(5, bw / 9);
        int ballR   = Math.max(10, bw / 4);  

        int baseR = shaftW + 2;
        g2.setColor(new Color(20, 20, 28));
        g2.fillOval(cx - baseR, cy - baseR, baseR * 2, baseR * 2);

        int shaftTopY = ky + ballR;            
        g2.setStroke(new BasicStroke(shaftW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2.setColor(new Color(0, 0, 0, 120));
        g2.drawLine(cx + 2, cy + 2, kx + 2, shaftTopY + 2);

        GradientPaint shaftPaint = new GradientPaint(
            cx - shaftW, 0, new Color(160, 165, 175),
            cx + shaftW, 0, new Color(90,  95, 105));
        g2.setPaint(shaftPaint);
        g2.drawLine(cx, cy, kx, shaftTopY);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(new Color(0, 0, 0, 100));
        g2.fillOval(kx - ballR + 3, ky - ballR + 3, ballR * 2, ballR * 2);

        Color ballLight = new Color(245, 120, 110);
        Color ballDark  = new Color(140, 35, 35);
        GradientPaint ballPaint = new GradientPaint(
            kx - ballR * 0.4f, ky - ballR * 0.5f, ballLight,
            kx + ballR * 0.4f, ky + ballR * 0.5f, ballDark);
        g2.setPaint(ballPaint);
        g2.fillOval(kx - ballR, ky - ballR, ballR * 2, ballR * 2);

        int hlW = Math.max(4, ballR / 2);
        int hlH = Math.max(3, ballR / 3);
        g2.setColor(new Color(255, 255, 255, 170));
        g2.fillOval(kx - ballR / 2 - hlW / 4, ky - ballR / 2 - hlH / 4, hlW, hlH);

        int aSize = Math.max(4, bw / 10);
        g2.setColor(new Color(255, 255, 255, 60));
        if (vertical) {
            
            int ay = by + aSize + 4;
            g2.fillPolygon(new int[]{ cx, cx - aSize, cx + aSize },
                           new int[]{ ay - aSize, ay, ay }, 3);
            
            int dy = by + bh - aSize - 4;
            g2.fillPolygon(new int[]{ cx, cx - aSize, cx + aSize },
                           new int[]{ dy + aSize, dy, dy }, 3);
        } else {
            
            int ax = bx + aSize + 4;
            g2.fillPolygon(new int[]{ ax - aSize, ax, ax },
                           new int[]{ cy, cy - aSize, cy + aSize }, 3);
            
            int rx2 = bx + bw - aSize - 4;
            g2.fillPolygon(new int[]{ rx2 + aSize, rx2, rx2 },
                           new int[]{ cy, cy - aSize, cy + aSize }, 3);
        }
    }

    private void drawPauseButton(Graphics2D g2) {
        if (pauseButton == null) return;
        g2.setColor(GameConstants.PAUSE_BG);
        g2.fillRoundRect(pauseButton.x, pauseButton.y, pauseButton.width, pauseButton.height, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        String lbl = (state == GameState.PAUSED) ? "RESUME" : "PAUSE";
        g2.drawString(lbl,
            pauseButton.x + (pauseButton.width  - fm.stringWidth(lbl)) / 2,
            pauseButton.y + (pauseButton.height  + fm.getAscent()) / 2 - 2);
    }

    private void drawPauseOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(offsetX, offsetY, boardSize, boardSize);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, tileSize * 2));
        FontMetrics fm = g2.getFontMetrics();
        String msg = "PAUSED";
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.PLAIN, 18));
        fm = g2.getFontMetrics();
        String sub = "Press P or tap RESUME to continue";
        g2.setColor(new Color(200, 200, 200));
        g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + tileSize + 10);
    }

    private void drawTitle(Graphics2D g2) {
        drawBoardBorder(g2);

        
        String title = "SLITHER KING";
        int titleFontSize = tileSize * 3;
        Font titleFont;
        FontMetrics fm;
        do {
            titleFont = new Font(GameConstants.FONT_NAME, Font.BOLD, titleFontSize);
            fm = g2.getFontMetrics(titleFont);
            if (fm.stringWidth(title) <= boardSize - tileSize * 2) break;
            titleFontSize -= 2;
        } while (titleFontSize > 16);
        g2.setFont(titleFont);
        fm = g2.getFontMetrics();
        int titleX = offsetX + (boardSize - fm.stringWidth(title)) / 2;
        int titleY = offsetY + boardSize / 4 + fm.getAscent();
        GradientPaint titleGrad = new GradientPaint(
            titleX, 0, new Color(0, 230, 255),
            titleX + fm.stringWidth(title), 0, new Color(0, 200, 120));
        g2.setPaint(titleGrad);
        g2.drawString(title, titleX, titleY);

        
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.PLAIN, 18));
        fm = g2.getFontMetrics();
        g2.setColor(new Color(200, 230, 255));
        String sub = "Arrow keys or joystick to move  •  P to pause";
        g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, titleY + tileSize * 2);

        
        g2.setColor(GameConstants.STAR_FILL);
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, 22));
        fm = g2.getFontMetrics();
        String hs = "All-time best: " + scores.getAllTime() + "   •   Mode: " + difficulty.getLabel() + " (1/2/3)";
        g2.drawString(hs, (getWidth() - fm.stringWidth(hs)) / 2, titleY + tileSize * 4);

        
        playButton = new Rectangle((getWidth() - 180) / 2, titleY + tileSize * 5 + 8, 180, 55);
        drawButton(g2, playButton, new Color(0, 200, 120), "PLAY");

        
        drawLegend(g2);
    }

    private void drawLegend(Graphics2D g2) {
        
        int legendFontSize = 13;
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.PLAIN, legendFontSize));
        FontMetrics fm = g2.getFontMetrics();
        int rowH = fm.getHeight() + 2;

        Object[][] items = {
            {GameConstants.FOOD_FILL,   "●", "+10 pts (normal)"},
            {GameConstants.BONUS_FILL,  "●", "+20 pts + speed boost (bonus)"},
            {GameConstants.POISON_FILL, "●", "-20 pts + shrink (poison)"},
            {GameConstants.STAR_FILL,   "★", "+50 pts once per level (star)"},
        };
        int totalH = items.length * rowH;
        int lx = offsetX + tileSize;
        int ly = offsetY + boardSize - totalH - 10;

        for (int i = 0; i < items.length; i++) {
            int y = ly + i * rowH + fm.getAscent();
            g2.setColor((Color) items[i][0]);
            g2.drawString((String) items[i][1], lx, y);
            g2.setColor(new Color(200, 200, 200));
            g2.drawString((String) items[i][2], lx + 18, y);
        }
    }

    private void drawGameOver(Graphics2D g2) {
        drawBoardBorder(g2);

        
        GradientPaint goOverlay = new GradientPaint(
            offsetX, offsetY, new Color(5, 15, 35, 230),
            offsetX + boardSize, offsetY + boardSize, new Color(0, 40, 80, 210));
        g2.setPaint(goOverlay);
        g2.fillRoundRect(offsetX, offsetY, boardSize, boardSize, 16, 16);

        
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, tileSize * 2));
        FontMetrics fm = g2.getFontMetrics();
        String msg = "GAME OVER";
        g2.setColor(new Color(255, 80, 80));
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2 - tileSize * 2);

        
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, 22));
        fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        String scoreLine = "Score: " + scores.getScore();
        g2.drawString(scoreLine, (getWidth() - fm.stringWidth(scoreLine)) / 2, getHeight() / 2 - tileSize / 2);

        g2.setFont(new Font(GameConstants.FONT_NAME, Font.PLAIN, 18));
        fm = g2.getFontMetrics();
        g2.setColor(GameConstants.STAR_FILL);
        String sessionLine = "Session: " + scores.getSession() + "   Best: " + scores.getAllTime() + "   Max Streak: x" + scores.getMaxStreak();
        g2.drawString(sessionLine, (getWidth() - fm.stringWidth(sessionLine)) / 2, getHeight() / 2 + tileSize);

        if (showRestart) {
            drawButton(g2, restartButton, new Color(0, 180, 255), "PLAY AGAIN");
            g2.setColor(new Color(180, 180, 180));
            g2.setFont(new Font(GameConstants.FONT_NAME, Font.PLAIN, 14));
            fm = g2.getFontMetrics();
            String hint = "or press R";
            g2.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2,
                restartButton.y + restartButton.height + 20);
        }
    }

    private void drawButton(Graphics2D g2, Rectangle btn, Color col, String label) {
        
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(btn.x + 3, btn.y + 3, btn.width, btn.height, 20, 20);
        
        g2.setColor(col);
        g2.fillRoundRect(btn.x, btn.y, btn.width, btn.height, 20, 20);
        
        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillRoundRect(btn.x + 4, btn.y + 4, btn.width - 8, btn.height / 2, 14, 14);
        
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(GameConstants.FONT_NAME, Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label,
            btn.x + (btn.width  - fm.stringWidth(label)) / 2,
            btn.y + (btn.height + fm.getAscent()) / 2 - 2);
    }

    

    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (state == GameState.TITLE) {
            if (k == KeyEvent.VK_1) { difficulty = Difficulty.CASUAL; repaint(); return; }
            if (k == KeyEvent.VK_2) { difficulty = Difficulty.CLASSIC; repaint(); return; }
            if (k == KeyEvent.VK_3) { difficulty = Difficulty.BLITZ; repaint(); return; }
            if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) { startGame(); return; }
        }
        if (state == GameState.GAME_OVER && showRestart && (k == KeyEvent.VK_R || k == KeyEvent.VK_SPACE)) { startGame(); return; }
        if ((k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE) && (state == GameState.PLAYING || state == GameState.PAUSED)) {
            togglePause(); return;
        }
        if (state != GameState.PLAYING) return;

        switch (k) {
            case KeyEvent.VK_UP -> snake.requestDirection(Direction.UP);
            case KeyEvent.VK_DOWN -> snake.requestDirection(Direction.DOWN);
            case KeyEvent.VK_LEFT -> snake.requestDirection(Direction.LEFT);
            case KeyEvent.VK_RIGHT -> snake.requestDirection(Direction.RIGHT);
            case KeyEvent.VK_W -> snake.requestDirection(Direction.UP);
            case KeyEvent.VK_S -> snake.requestDirection(Direction.DOWN);
            case KeyEvent.VK_A -> snake.requestDirection(Direction.LEFT);
            case KeyEvent.VK_D -> snake.requestDirection(Direction.RIGHT);
        }
    }

    @Override public void keyTyped(KeyEvent e)   {}
    @Override public void keyReleased(KeyEvent e) {}

    @Override public void mouseClicked(MouseEvent e) {
        Point p = e.getPoint();
        if (state == GameState.TITLE && playButton != null && playButton.contains(p)) {
            startGame(); return;
        }
        if (state == GameState.GAME_OVER && showRestart && restartButton != null && restartButton.contains(p)) {
            startGame(); return;
        }
        if (pauseButton != null && pauseButton.contains(p)
                && (state == GameState.PLAYING || state == GameState.PAUSED)) {
            togglePause();
        }
    }

    @Override public void mousePressed(MouseEvent e) {
        touchStart = e.getPoint();
        if (leftJoyBase  != null && leftJoyBase.contains(touchStart))  { isDraggingLeft  = true; updateLeftJoy(touchStart);  }
        if (rightJoyBase != null && rightJoyBase.contains(touchStart)) { isDraggingRight = true; updateRightJoy(touchStart); }
    }

    @Override public void mouseReleased(MouseEvent e) {
        if (isDraggingLeft)  { isDraggingLeft  = false; leftJoyKnob  = centreOf(leftJoyBase);  }
        if (isDraggingRight) { isDraggingRight = false; rightJoyKnob = centreOf(rightJoyBase); }
        touchStart = null;
        repaint();
    }

    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e)  {}

    private void handleDrag(Point p) {
        if (isDraggingLeft)  { updateLeftJoy(p);  repaint(); }
        if (isDraggingRight) { updateRightJoy(p); repaint(); }
    }

    
    private void updateLeftJoy(Point touch) {
        if (leftJoyBase == null) return;
        int cx  = leftJoyBase.x + leftJoyBase.width  / 2;
        int cy  = leftJoyBase.y + leftJoyBase.height / 2;
        int max = leftJoyBase.height / 3;
        int dx  = touch.x - cx;
        int dy  = touch.y - cy;
        
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist > max) { dx = (int)(dx * max / dist); dy = (int)(dy * max / dist); }
        leftJoyKnob = new Point(cx + dx, cy + dy);
        if (state != GameState.PLAYING) return;
        if      (dy >  max / 3) snake.requestDirection(Direction.DOWN);
        else if (dy < -max / 3) snake.requestDirection(Direction.UP);
    }

    
    private void updateRightJoy(Point touch) {
        if (rightJoyBase == null) return;
        int cx  = rightJoyBase.x + rightJoyBase.width  / 2;
        int cy  = rightJoyBase.y + rightJoyBase.height / 2;
        int max = rightJoyBase.width / 3;
        int dx  = touch.x - cx;
        int dy  = touch.y - cy;
    
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist > max) { dx = (int)(dx * max / dist); dy = (int)(dy * max / dist); }
        rightJoyKnob = new Point(cx + dx, cy + dy);
        if (state != GameState.PLAYING) return;
        if      (dx >  max / 3) snake.requestDirection(Direction.RIGHT);
        else if (dx < -max / 3) snake.requestDirection(Direction.LEFT);
    }

    private void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
            stop(gameTimer);
            stop(foodMoveTimer);
            stop(obstacleTimer);
            if (isSpeedBoostActive) stop(speedBoostTimer);
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
            if (gameTimer != null) gameTimer.start();
            if (foodMoveTimer != null) foodMoveTimer.start();
            if (obstacleTimer != null) obstacleTimer.start();
            if (isSpeedBoostActive && speedBoostTimer != null) speedBoostTimer.start();
        }
        repaint();
    }

    

    private static Point centreOf(Rectangle r) {
        return new Point(r.x + r.width / 2, r.y + r.height / 2);
    }

    
    private static java.util.List<FoodManager.Rectangle2D> toRect2D(java.util.List<Rectangle> rects) {
        java.util.List<FoodManager.Rectangle2D> out = new java.util.ArrayList<>(rects.size());
        for (Rectangle r : rects) out.add(new FoodManager.Rectangle2D(r.x, r.y, r.width, r.height));
        return out;
    }
}






