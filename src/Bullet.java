import java.awt.*;

public class Bullet {

    int x, y;
    int speed = 10;
    String direction;

    public Bullet(int x, int y, String direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    public void update() {
        switch (direction) {
            case "RIGHT": x += speed; break;
            case "LEFT": x -= speed; break;
            case "UP": y -= speed; break;
        }
    }

    public void draw(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillRect(x, y, 10, 10);
    }
}