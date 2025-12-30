package colorgame;

import javax.swing.*;
import java.awt.*;

public class ColorCard extends JButton {
    private Color primaryColor;
    private boolean isOpen = false;
    private boolean isMatch = false;

    public ColorCard(Color color) {
        this.primaryColor = color;
        
        this.setContentAreaFilled(true); 
        this.setOpaque(true);          
        this.setBorderPainted(false);   
        this.setFocusPainted(false);   
        
        this.setBackground(new Color(230, 230, 230));
    }

    public void openCard() {
        isOpen = true;
        this.setBackground(primaryColor); 
    }

    public void closeCard() {
        isOpen = false;
        this.setBackground(new Color(230, 230, 230));
    }

    public Color getPrimaryColor() { return primaryColor; }
    public boolean isOpen() { return isOpen; }
    public boolean isMatch() { return isMatch; }
    public void setIsMatch(boolean isMatch) { this.isMatch = isMatch; }
}