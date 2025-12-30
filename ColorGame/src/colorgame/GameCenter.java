package colorgame;

import javax.swing.*;
import java.awt.*;

public class GameCenter extends JFrame {
    private Image backgroundImage;
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private ColorSequence memoryGame;
    private CatchGame catchGame;
    private ColorMatchGame matchingGame;

    public GameCenter() {
        setTitle("COLOR WORLD - KIDS EDITION");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 750);
        setResizable(false);
        
        try {
            backgroundImage = new ImageIcon(getClass().getResource("background.png")).getImage();
        } catch(Exception e) {
            System.err.println("Backround image is not found!");
        }
        
        memoryGame = new ColorSequence(this);
        catchGame = new CatchGame(this);
        matchingGame = new ColorMatchGame(this);

        mainPanel.add(new MenuPanel(), "MENU");
        mainPanel.add(memoryGame, "MEMORY");
        mainPanel.add(catchGame, "CATCH");
        mainPanel.add(matchingGame, "MATCHING");

        add(mainPanel);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private class MenuPanel extends JPanel {
        public MenuPanel() {
            setLayout(new GridLayout(4, 1, 30, 30));
            setOpaque(false); 
            setBorder(BorderFactory.createEmptyBorder(60, 150, 60, 150));

            JLabel title = new JLabel("COLOR WORLD", SwingConstants.CENTER);
            title.setForeground(new Color(255, 234, 167));
            title.setFont(new Font("Comic Sans MS", Font.BOLD, 45));

            JButton b1 = createMenuButton("MEMORY GAME", new Color(255, 118, 117));
            JButton b2 = createMenuButton("CATCH GAME", new Color(85, 239, 196));
            JButton b3 = createMenuButton("MATCHING GAME", new Color(116, 185, 255));

            b1.addActionListener(e -> { memoryGame.resetGame(); cardLayout.show(mainPanel, "MEMORY"); });
            b2.addActionListener(e -> { catchGame.resetToStart(); cardLayout.show(mainPanel, "CATCH"); });
            b3.addActionListener(e -> { 
                matchingGame.showDifficultySelection(); 
                cardLayout.show(mainPanel, "MATCHING"); 
            });

            add(title); add(b1); add(b2); add(b3);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    private JButton createMenuButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 5, true));
        return btn;
    }

    public void returnToMenu() { cardLayout.show(mainPanel, "MENU"); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameCenter());
        
    }
}