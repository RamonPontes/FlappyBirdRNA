package game;

import javax.swing.*;
import java.awt.*;

public class Pipe {
    public static final int WIDTH = 43;
    public static final Image PIPE_IMAGE_TOP = new ImageIcon("src/game/img/top.png").getImage();
    public static final Image PIPE_IMAGE_BOTTOM = new ImageIcon("src/game/img/bottom.png").getImage();

    private final boolean isTop;
    private int height;
    private int y;

    private int x = FlappyBird.WIDTH;

    public Pipe(int height, int y, boolean isTop) {
        this.height = height;
        this.y = y;
        this.isTop = isTop;
    }

    public void update() {
        x -= 5;
    }

    public void draw(Graphics g) {
        if (isTop)
            g.drawImage(PIPE_IMAGE_TOP, x, y, WIDTH, height, null);
        else
            g.drawImage(PIPE_IMAGE_BOTTOM, x, y, WIDTH, height, null);
    }

    public int getX() {
        return x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, height);
    }

    public boolean intersects(int otherX, int otherY, int otherWidth, int otherHeight) {
        return otherX < x + WIDTH &&
                otherX + otherWidth > x &&
                otherY < y + height &&
                otherY + otherHeight > y;
    }
}