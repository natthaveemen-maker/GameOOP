import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Game extends JPanel implements ActionListener, KeyListener {

    Players player = new Players();
    ArrayList<Bullet> bullets = new ArrayList<>();

    Timer timer = new Timer(16, this);

    boolean left, right, up;

    public Game() {
        setFocusable(true);
        addKeyListener(this);
        timer.start();
    }

    public void addNotify() {
        super.addNotify();
        requestFocus(); // สำคัญมาก! ทำให้กดปุ่มติด
    }

    public void actionPerformed(ActionEvent e) {
        if (left) player.moveLeft();
        if (right) player.moveRight();


        player.update();

        for (Bullet b : bullets) {
            b.update();
        }

        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        player.draw(g);

        for (Bullet b : bullets) {
            b.draw(g);
        }
    }

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A) left = true;
        if (key == KeyEvent.VK_D) right = true;
        if (key == KeyEvent.VK_W) up = true;
        if (key == KeyEvent.VK_SPACE) player.jump();

        if (key == KeyEvent.VK_J) {
            bullets.add(new Bullet(
                    player.x + 20,
                    player.y + 20,
                    player.direction
            ));
        }
    }

    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A) left = false;
        if (key == KeyEvent.VK_D) right = false;
        if (key == KeyEvent.VK_W) up = false;
    }

    public void keyTyped(KeyEvent e) {}
}