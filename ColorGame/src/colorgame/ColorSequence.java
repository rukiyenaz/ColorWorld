package colorgame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class ColorSequence extends JPanel implements ActionListener {

    private GameCenter mainFrame;
    private String status = "START_SCREEN"; 
    
    private String centerMessage = "CLICK TO START"; 
    
    DataBaseManager db; 
    String oyuncuAdi = "Gamer1";

    final int COLOR_SPEED = 1500;
    final int LIGHT_DURATION = 800;

    final Color[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW};
    final String[] soundFiles = {"RED.wav", "GREEN.wav", "BLUE.wav", "YELLOW.wav"};

    JPanel screenPanel;
    JButton[] buttons = new JButton[4];
    
    JLabel scoreLabel, levelLabel, bestScoreLabel; 

    ArrayList<Integer> sequenceList = new ArrayList<>();
    int userStep = 0;
    boolean userTurn = false;
    int score = 0, level = 1;

    public ColorSequence(GameCenter mainFrame) {
        db = new DataBaseManager(); 
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(255, 245, 230));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10)); 
        topPanel.setBackground(new Color(135, 206, 250)); 
        topPanel.setPreferredSize(new Dimension(0, 80));
        topPanel.setBorder(BorderFactory.createMatteBorder(0,0,3,0, new Color(100, 180, 240)));

        bestScoreLabel = createBubbleLabel("Best: 0", new Color(255, 193, 7)); 
        levelLabel = createBubbleLabel("Level: 1", new Color(156, 39, 176));  
        scoreLabel = createBubbleLabel("Score: 0", new Color(255, 87, 34));   
        
        updateBestScore();
        
        StyledBackButton backBtn = new StyledBackButton();
        backBtn.setPreferredSize(new Dimension(100, 40));
        backBtn.addActionListener(e -> {
            resetGame();
            mainFrame.returnToMenu();
        });
        
        topPanel.add(levelLabel);
        topPanel.add(scoreLabel);
        topPanel.add(bestScoreLabel);
        topPanel.add(backBtn);

        add(topPanel, BorderLayout.NORTH);

        screenPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (centerMessage != null && !centerMessage.isEmpty()) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Comic Sans MS", Font.BOLD, 36)); 
                    FontMetrics fm = g2.getFontMetrics();
                    int msgX = (getWidth() - fm.stringWidth(centerMessage)) / 2;
                    int msgY = (getHeight() / 2) - 20; 
                    
                    g2.setColor(new Color(0,0,0,100));
                    g2.drawString(centerMessage, msgX + 2, msgY + 2);
                    
                    g2.setColor(Color.WHITE);
                    g2.drawString(centerMessage, msgX, msgY);
                }
                
                if (status.equals("PLAYING")) {
                    int totalSteps = sequenceList.size(); 
                    int boxSize = 20; 
                    int gap = 10;     
                    
                    int totalWidth = (totalSteps * boxSize) + ((totalSteps - 1) * gap);
                    int startX = (getWidth() - totalWidth) / 2;
                    int startY = getHeight() - 50; 

                    for (int i = 0; i < totalSteps; i++) {
                        int x = startX + (i * (boxSize + gap));
                        
                        g2.setColor(Color.DARK_GRAY);
                        g2.setStroke(new BasicStroke(2));
                        g2.drawRect(x, startY, boxSize, boxSize);

                        if (i < userStep) {
                            g2.setColor(new Color(46, 204, 113)); 
                            g2.fillRect(x, startY, boxSize, boxSize);
                            
                            g2.setColor(Color.WHITE);
                            g2.setStroke(new BasicStroke(3));
                            g2.drawLine(x + 5, startY + 10, x + 9, startY + 16); 
                            g2.drawLine(x + 9, startY + 16, x + 16, startY + 5); 
                        }
                    }
                }
            }
        };
        screenPanel.setBackground(Color.BLACK);
        screenPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18),
                BorderFactory.createLineBorder(new Color(60, 60, 60), 6, true)
        ));
        
        screenPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (status.equals("START_SCREEN")) {
                    status = "PLAYING";
                    startNewLevel();
                }
            }
        });
        add(screenPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 4, 14, 14));
        btnPanel.setBorder(new EmptyBorder(18, 18, 18, 18));
        btnPanel.setBackground(new Color(255, 245, 230));
        btnPanel.setPreferredSize(new Dimension(0, 150));

        for (int i = 0; i < 4; i++) {
            buttons[i] = new RoundedButton(""); 
            buttons[i].setBackground(colors[i]);
            buttons[i].setActionCommand(String.valueOf(i));
            buttons[i].addActionListener(this);
            btnPanel.add(buttons[i]);
        }
        add(btnPanel, BorderLayout.SOUTH);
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

    public void resetGame() {
        status = "START_SCREEN";
        score = 0;
        level = 1;
        sequenceList.clear();
        userTurn = false;
        userStep = 0;
        
        updateBestScore();
        updateHUD("CLICK TO START"); 
        updateStats(); 
        
        screenPanel.setBackground(Color.BLACK);
        repaint();
    }

    private void updateHUD(String message) {
        this.centerMessage = message;
        screenPanel.repaint();
    }
    
    private void updateStats() {
        scoreLabel.setText("Score: " + score);
        levelLabel.setText("Level: " + level);
    }

    public void startNewLevel() {
        if (!status.equals("PLAYING")) return;
        userTurn = false;
        userStep = 0;
        updateStats(); 
        updateHUD("WATCH... (Lvl " + level + ")");
        sequenceList.add(new Random().nextInt(4));
        
        Timer delay = new Timer(1000, e -> playSequence());
        delay.setRepeats(false);
        delay.start();
    }

    public void playSequence() {
        Timer sequenceTimer = new Timer(COLOR_SPEED, new ActionListener() {
            int i = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (i < sequenceList.size()) {
                    showColorOnScreen(sequenceList.get(i));
                    i++;
                    if (i == sequenceList.size()) {
                        ((Timer) e.getSource()).stop();
                        Timer turnSwitch = new Timer(LIGHT_DURATION + 200, evt -> {
                            userTurn = true;
                            updateHUD("YOUR TURN!");
                        });
                        turnSwitch.setRepeats(false);
                        turnSwitch.start();
                    }
                }
            }
        });
        sequenceTimer.start();
    }

    private void showColorOnScreen(int index) {
        screenPanel.setBackground(colors[index]);
        new SoundPlayer(soundFiles[index]).play(); 
        Timer off = new Timer(LIGHT_DURATION, e -> screenPanel.setBackground(Color.BLACK));
        off.setRepeats(false);
        off.start();
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if (!userTurn || !status.equals("PLAYING")) return;

        int clickedIndex = Integer.parseInt(e.getActionCommand());
        screenPanel.setBackground(colors[clickedIndex]);
        new SoundPlayer(soundFiles[clickedIndex]).play();
        
        screenPanel.repaint();

        Timer shortOff = new Timer(200, evt -> screenPanel.setBackground(Color.BLACK));
        shortOff.setRepeats(false);
        shortOff.start();

        if (clickedIndex == sequenceList.get(userStep)) {
            userStep++;
            if (userStep == sequenceList.size()) {

                score += 10;
                level++;
                updateStats(); 

                db.saveData("ColorSequence", oyuncuAdi, level, score, 0);
                updateBestScore(); 

                userTurn = false;
                updateHUD("GREAT!");

                Timer next = new Timer(1500, evt -> startNewLevel());
                next.setRepeats(false);
                next.start();
            }
        } else {
            userTurn = false; 
            updateHUD("OOPS! TRY AGAIN");
            new SoundPlayer("miss.wav").play(); 

            Timer retry = new Timer(1500, evt -> {
                userStep = 0;
                playSequence(); 
            });
            retry.setRepeats(false);
            retry.start();
        }
    }

    static class RoundedButton extends JButton {
        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            g2.dispose();
            super.paintComponent(g);
        }
    }
    
    private void updateBestScore() {
        int best = db.getBestScore("ColorSequence", oyuncuAdi);
        bestScoreLabel.setText("Best: " + best);
    }
}