
package colorgame;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;


public class Ball {
    private Color color;
    private int x;
    private int y;
    private int speed;
    private final int size =40 ;

    public Ball(int x, Color color, int speed) {
        this.x = x;
        this.color = color;
        this.y = 0;
        this.speed = speed;
    }

    public void move() {
        y += speed;
    }

    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, size, size);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }

    public Color getColor() {
        return color;
    }

    public int getY() {
        return y;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }
}

