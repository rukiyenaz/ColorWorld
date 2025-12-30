package colorgame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class ColorMatchGame extends JPanel implements ActionListener {
    
    DataBaseManager db;
    String userName = "Gamer1";
    private JLabel bestScoreLabel; 
    
    private GameCenter mainFrame;
    private JPanel gamePanel;
    private JLabel scoreLabel, timeLabel, levelLabel;
    private Image backgroundImage;
    
    private String status = "SELECT_MODE"; 
    
    private ColorCard firstChoosen = null, secondChoosen = null;
    private Timer closeTimer, gameTimer;
    
    private int score = 0, matchCount = 0, passedTime = 0, level = 1;
    private int row = 4, column = 4; 
    private boolean gameOver = false;
    private ArrayList<String> levelOverview = new ArrayList<>();

    public ColorMatchGame(GameCenter mainFrame) {
        db = new DataBaseManager(); 
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        
        try { backgroundImage = new ImageIcon(getClass().getResource("background.png")).getImage(); } catch(Exception e) {}

        // --- 1. ÜST PANEL ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        topPanel.setBackground(new Color(135, 206, 250)); 
        topPanel.setBorder(BorderFactory.createMatteBorder(0,0,3,0, new Color(100, 180, 240)));

        levelLabel = createBubbleLabel("Diff: -", new Color(156, 39, 176));   
        timeLabel = createBubbleLabel("Time: 0s", new Color(255, 87, 34));    
        scoreLabel = createBubbleLabel("Score: 0", new Color(46, 204, 113));  
        bestScoreLabel = createBubbleLabel("Best: -", new Color(255, 193, 7)); 
        
        StyledBackButton backBtn = new StyledBackButton();
        backBtn.setPreferredSize(new Dimension(100, 40));
        backBtn.addActionListener(e -> { stopSystems(); mainFrame.returnToMenu(); });

        topPanel.add(levelLabel); 
        topPanel.add(timeLabel); 
        topPanel.add(scoreLabel); 
        topPanel.add(bestScoreLabel); 
        topPanel.add(backBtn);
        
        add(topPanel, BorderLayout.NORTH);

        gamePanel = new JPanel();
        gamePanel.setOpaque(false);
        add(gamePanel, BorderLayout.CENTER);

        gameTimer = new Timer(1000, e -> { passedTime++; timeLabel.setText("Time: " + passedTime + "s"); });
        closeTimer = new Timer(500, e -> {
            if (firstChoosen != null) firstChoosen.closeCard();
            if (secondChoosen != null) secondChoosen.closeCard();
            firstChoosen = null; secondChoosen = null; closeTimer.stop();
        });

        showDifficultySelection();
    }

    private void stopSystems() {
        if(gameTimer != null) gameTimer.stop();
        if(closeTimer != null) closeTimer.stop();
    }
    
    private String getGameKey() {
        if (level == 2) return "MemoryGame_Medium";
        if (level == 3) return "MemoryGame_Hard";
        return "MemoryGame_Easy"; 
    }

    private void updateBestScore() {
        String key = getGameKey(); 
        int bestTime = db.getBestTime(key, userName); 
        
        if (bestTime == 0) {
            bestScoreLabel.setText("Best: -"); 
        } else {
            bestScoreLabel.setText("Best: " + bestTime + "s");
        }
    }

    public void showDifficultySelection() {
        status = "SELECT_MODE";
        gamePanel.removeAll();
        gamePanel.setLayout(new GridBagLayout()); 
        
        JPanel buttonContainer = new JPanel(new GridLayout(3, 1, 20, 20));
        buttonContainer.setOpaque(false);

        JLabel title = new JLabel("CHOOSE DIFFICULTY", SwingConstants.CENTER);
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        
        RoundedButton easyBtn = new RoundedButton("EASY (4x4)");
        easyBtn.setBackground(new Color(46, 204, 113)); 
        easyBtn.addActionListener(e -> startGame(4, 4, 1));

        RoundedButton mediumBtn = new RoundedButton("MEDIUM (6x6)");
        mediumBtn.setBackground(new Color(255, 165, 0)); 
        mediumBtn.addActionListener(e -> startGame(6, 6, 2));

        RoundedButton hardBtn = new RoundedButton("HARD (8x8)");
        hardBtn.setBackground(new Color(231, 76, 60)); 
        hardBtn.addActionListener(e -> startGame(8, 8, 3));
        
        Dimension btnSize = new Dimension(300, 60);
        easyBtn.setPreferredSize(btnSize);
        mediumBtn.setPreferredSize(btnSize);
        hardBtn.setPreferredSize(btnSize);

        buttonContainer.add(easyBtn);
        buttonContainer.add(mediumBtn);
        buttonContainer.add(hardBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gamePanel.add(title, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(30, 0, 0, 0);
        gamePanel.add(buttonContainer, gbc);

        gamePanel.revalidate();
        gamePanel.repaint();
    }
    
    public void startGame(int r, int c, int lvl) {
        this.row = r;
        this.column = c;
        this.level = lvl; 

        updateBestScore(); 
        
        status = "PLAYING";
        
        gamePanel.setVisible(true); 
        
        gamePanel.removeAll();
        gamePanel.setLayout(new GridLayout(row, column, 10, 10));
        gamePanel.setBorder(new EmptyBorder(20, 20, 20, 20)); 

        matchCount = 0; 
        passedTime = 0; 
        score = 0;
        gameOver = false;
        
        String difficultyName = (level == 1) ? "Easy" : (level == 2) ? "Medium" : "Hard";
        levelLabel.setText(difficultyName);
        scoreLabel.setText("Score: 0");
        timeLabel.setText("Time: 0s");
        
        ArrayList<Color> colors = GameLogic.createColors(row, column);
        for (Color col : colors) {
            ColorCard kart = new ColorCard(col);
            kart.addActionListener(this);
            gamePanel.add(kart);
        }
        
        gamePanel.revalidate(); 
        gamePanel.repaint();
        this.repaint(); 
        gameTimer.restart();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (closeTimer.isRunning() || gameOver) return;
        ColorCard clicked = (ColorCard) e.getSource();
        if (clicked.isOpen() || clicked.isMatch()) return;

        clicked.openCard();
        if (firstChoosen == null) { firstChoosen = clicked; } 
        else {
            secondChoosen = clicked;
            if (firstChoosen.getPrimaryColor().equals(secondChoosen.getPrimaryColor())) {
                firstChoosen.setIsMatch(true); secondChoosen.setIsMatch(true);
                firstChoosen = null; secondChoosen = null;
                
                score += 10; 
                scoreLabel.setText("Score: " + score);
                matchCount += 2;
                
                if (matchCount == row * column) { levelDone(); }
            } else { closeTimer.start(); }
        }
    }

    private void levelDone() {
        gameTimer.stop();
        gameOver = true;
        
        String key = getGameKey();
        db.saveData(key, userName, level, score, passedTime);
        
        updateBestScore();
        
        gamePanel.setVisible(false); 
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        
        if (status.equals("SELECT_MODE")) {
            g.setColor(new Color(0, 0, 0, 100));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        
        if (gameOver) drawEndScreen((Graphics2D) g);
    }

    private void drawEndScreen(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, getWidth(), getHeight());
        
        int pW = 550, pH = 450;
        int x = (getWidth() - pW) / 2, y = (getHeight() - pH) / 2;
        
        g2.setColor(new Color(85, 239, 196));
        g2.fillRoundRect(x, y, pW, pH, 40, 40);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x, y, pW, pH, 40, 40);

        g2.setColor(new Color(45, 52, 54));
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        
        FontMetrics fm = g2.getFontMetrics();
        String title = "LEVEL COMPLETED! 🎉";
        g2.drawString(title, x + (pW - fm.stringWidth(title))/2, y + 100);
        
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        g2.drawString("Time: " + passedTime + "s", x + 190, y + 200);
        g2.drawString("Score: " + score, x + 190, y + 250);
        
        int btnWidth = 200;
        int btnHeight = 60;
        int gap = 30;
        
        int btn1X = x + (pW - (btnWidth * 2 + gap)) / 2; 
        int btn2X = btn1X + btnWidth + gap;
        int btnY = y + 350;

        g2.setColor(new Color(46, 204, 113)); 
        g2.fillRoundRect(btn1X, btnY, btnWidth, btnHeight, 30, 30);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(btn1X, btnY, btnWidth, btnHeight, 30, 30);
        
        g2.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
        String txt1 = "PLAY AGAIN";
        g2.drawString(txt1, btn1X + (btnWidth - g2.getFontMetrics().stringWidth(txt1))/2, btnY + 40);

        g2.setColor(new Color(231, 76, 60)); 
        g2.fillRoundRect(btn2X, btnY, btnWidth, btnHeight, 30, 30);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(btn2X, btnY, btnWidth, btnHeight, 30, 30);
        
        String txt2 = "MENU";
        g2.drawString(txt2, btn2X + (btnWidth - g2.getFontMetrics().stringWidth(txt2))/2, btnY + 40);

        if (this.getMouseListeners().length == 0) {
            this.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (gameOver) {
                        int mx = e.getX();
                        int my = e.getY();
                        
                        if (mx >= btn1X && mx <= btn1X + btnWidth && my >= btnY && my <= btnY + btnHeight) {
                            startGame(row, column, level); 
                            removeMouseListener(this); 
                        }
                        else if (mx >= btn2X && mx <= btn2X + btnWidth && my >= btnY && my <= btnY + btnHeight) {
                            mainFrame.returnToMenu(); 
                            removeMouseListener(this);
                        }
                    }
                }
            });
        }
    }

    private JLabel createBubbleLabel(String text, Color bgColor) {
        JLabel label = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g);
            }
        };
        label.setOpaque(false);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        label.setPreferredSize(new Dimension(120, 40));
        return label;
    }
    
    static class RoundedButton extends JButton {
        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
            g2.setColor(new Color(0,0,0,50));
            g2.fillRoundRect(5, getHeight()-10, getWidth()-10, 10, 40, 40);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}