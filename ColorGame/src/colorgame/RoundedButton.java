package colorgame;

import javax.swing.*;
import java.awt.*;

public class RoundedButton extends JButton {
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
        
        g2.setColor(getBackground().darker());
        g2.fillRoundRect(0, 5, getWidth(), getHeight()-5, 40, 40);
        
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight()-5, 40, 40);
        
        g2.setColor(new Color(255, 255, 255, 100));
        g2.fillOval(getWidth()/4, 5, getWidth()/2, 10);
        
        g2.dispose();
        super.paintComponent(g);
    }
}