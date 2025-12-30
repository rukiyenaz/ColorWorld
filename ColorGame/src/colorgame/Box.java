
package colorgame;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Box {
    private int x;
    private int y;
    private final int width = 120;
    private final int height = 30;
    private Color color;

    public Box(int x, int y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
    }

    public void draw(Graphics g) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void setX(int mouseX) {
    x = mouseX - width / 2;

    if (x < 0) {
        x = 0; 
    }
    
    int maxW = 850 - width; 
    if (x > maxW) {
        x = maxW;
    }
}

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}