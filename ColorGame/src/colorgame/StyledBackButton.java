package colorgame;

import javax.swing.*;
import java.awt.*;

public class StyledBackButton extends JButton {
    public StyledBackButton() {
        super("BACK");
        setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        setBackground(new Color(253, 203, 110)); 
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorder(BorderFactory.createLineBorder(Color.WHITE, 3, true));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2.setColor(getBackground().darker());
        g2.fillRoundRect(0, 4, getWidth(), getHeight()-4, 20, 20);
        
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight()-4, 20, 20);
        
        g2.dispose();
        super.paintComponent(g);
    }
}