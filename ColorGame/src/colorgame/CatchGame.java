package colorgame;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class CatchGame extends JPanel implements ActionListener, MouseListener, MouseMotionListener {
    
    private static final Color[] COLORS = {Color.BLUE, Color.RED, Color.GREEN, Color.YELLOW};
    private Random random = new Random();
    private Image backgroundImage;
    private SoundPlayer catchSound, missSound, backgroundMusic;
    private GameCenter mainFrame;
    private String status = "START";
    private Box box;
    private ArrayList<Ball> balls;
    private Timer timer, ballTimer;
    private int score = 0, lives = 3, ballSpeed = 3;
    private final int WIDTH = 850, HEIGHT = 750;
    
    DataBaseManager db;
    String oyuncuAdi = "Oyuncu1";
    private int bestScore = 0;

    public CatchGame(GameCenter mainFrame) {
        db = new DataBaseManager(); 
        bestScore = db.getBestScore("TopYakalama", oyuncuAdi);
        
        this.mainFrame = mainFrame;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setLayout(null); 
        
        addMouseListener(this);
        addMouseMotionListener(this);

        StyledBackButton backBtn = new StyledBackButton();
        backBtn.setBounds(WIDTH - 155, 15, 140, 45); 
        backBtn.addActionListener(e -> {
            stopGame();
            mainFrame.returnToMenu();
        });
        add(backBtn);

        box = new Box(350, 650, COLORS[random.nextInt(COLORS.length)]);
        balls = new ArrayList<>();
        timer = new Timer(15, this);
        ballTimer = new Timer(1200, e -> { if(status.equals("PLAYING")) spawnBall(); });

        try {
            backgroundImage = new ImageIcon(getClass().getResource("background.png")).getImage();
        } catch(Exception e) {
            System.err.println("Backround image is not found!");
        }
        
        catchSound = new SoundPlayer("catch.wav");
        missSound = new SoundPlayer("miss.wav");
        backgroundMusic = new SoundPlayer("background_music.wav");
    }

    private void spawnBall() {
        int xPos = random.nextInt(WIDTH - 60) + 30;
        balls.add(new Ball(xPos, COLORS[random.nextInt(COLORS.length)], ballSpeed));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null) g2.drawImage(backgroundImage, 0, 0, WIDTH, HEIGHT, this);

        if (status.equals("START")) {
            drawStartScreen(g2);
        } else if (status.equals("PLAYING")) {
            box.draw(g2);
            for (Ball b : balls) b.draw(g2);
            drawHUD(g2);
        } else if (status.equals("GAME_OVER")) {
            drawGameOver(g2);
        }
    }

    private void drawStartScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRoundRect(WIDTH / 2 - 200, HEIGHT / 2 - 50, 400, 100, 30, 30);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        g2.drawString("CLICK TO START", WIDTH / 2 - 170, HEIGHT / 2 + 15);
    }

    private void drawHUD(Graphics2D g2) {
        
        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRoundRect(15, 15, 150, 45, 20, 20);
        g2.setColor(new Color(45, 52, 54));
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
        g2.drawString("Score: " + score, 30, 47);

        g2.setColor(new Color(255, 121, 121, 220));
        g2.fillRoundRect(15, 70, 150, 45, 20, 20); 
        g2.setColor(Color.WHITE);
        g2.drawString("❤ Lives: " + lives, 30, 102);

        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRoundRect(15, 125, 150, 45, 20, 20);
        g2.setColor(new Color(45, 52, 54));
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        g2.drawString("Target:", 25, 155);
        
        g2.setColor(box.getColor());
        g2.fillOval(105, 134, 28, 28);
        g2.setColor(new Color(255, 255, 255, 150)); 
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(105, 134, 28, 28);
        
        g2.setColor(new Color(255, 215, 0, 220)); 
        g2.fillRoundRect(WIDTH - 160, 70, 140, 45, 20, 20); 
        g2.setColor(new Color(45, 52, 54));
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        g2.drawString("Best: " + bestScore, WIDTH - 145, 100);
    }

    private void drawGameOver(Graphics2D g2) {
        g2.setColor(new Color(45, 52, 54, 200));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setColor(new Color(255, 118, 117));
        g2.fillRoundRect(WIDTH / 2 - 200, HEIGHT / 2 - 100, 400, 200, 40, 40);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(WIDTH / 2 - 200, HEIGHT / 2 - 100, 400, 200, 40, 40);

        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 45));
        g2.drawString("GAME OVER", WIDTH / 2 - 135, HEIGHT / 2 - 20);

        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 25));
        g2.drawString("Final Score: " + score, WIDTH / 2 - 90, HEIGHT / 2 + 30);
        
        g2.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        g2.drawString("Click to Play Again!", WIDTH / 2 - 85, HEIGHT / 2 + 70);
    }

    private void checkSpeedUp() {
        if (score > 0 && score % 100 == 0) {
            ballSpeed++;
            int newDelay = ballTimer.getDelay() - 100;
            if (newDelay >= 300) ballTimer.setDelay(newDelay);

            Color oldColor = box.getColor();
            Color newColor;
            do {
                newColor = COLORS[random.nextInt(COLORS.length)];
            } while (newColor.equals(oldColor));

            box.setColor(newColor);
            System.out.println("Level Up! New Target Color: " + newColor);
        }
    }

    public void resetToStart() {
        status = "START"; 
        stopGame(); 
        score = 0; 
        lives = 3; 
        ballSpeed = 3;
        balls.clear(); 
        
        bestScore = db.getBestScore("CatchBall", oyuncuAdi);
        
        repaint();
        
    }

    private void stopGame() {
        timer.stop(); 
        ballTimer.stop(); 
        backgroundMusic.stop(); 
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if (status.equals("PLAYING")) {
            for (int i = balls.size() - 1; i >= 0; i--) {
                Ball b = balls.get(i); 
                b.move();
                
                if (b.getBounds().intersects(box.getBounds())) {
                    if (b.getColor().equals(box.getColor())) { 
                        score += 25; 
                        catchSound.play(); 
                        checkSpeedUp(); 
                    } else { 
                        lives--; 
                        missSound.play(); 
                    }
                    balls.remove(i);
                } else if (b.getY() > HEIGHT) {
                    if (b.getColor().equals(box.getColor())) { 
                        lives--; 
                        missSound.play(); 
                    }
                    balls.remove(i);
                }
            }
            
            if (lives <= 0) { 
                db.saveData("CatchBall", oyuncuAdi, 0, score, 0);
                bestScore = db.getBestScore("CatchBall", oyuncuAdi);
                
                status = "GAME_OVER"; 
                stopGame(); 
            }
            repaint();
        }
    }

    @Override
    public void mousePressed(MouseEvent e) { 
        if (status.equals("START") || status.equals("GAME_OVER")) { 
            status = "PLAYING"; 
            score = 0;
            lives = 3;
            ballSpeed = 3;
            balls.clear();
            timer.start(); 
            ballTimer.start(); 
            backgroundMusic.loop(); 
        } 
    }
    

    @Override 
    public void mouseMoved(MouseEvent e) { 
        if (status.equals("PLAYING")) box.setX(e.getX()); 
    }

    @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    
    
}