import javax.swing.*;

public class GameWindow extends JFrame {

    public GameWindow() {
        setTitle("Run and Gun Game");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // อยู่กลางจอ

        Game game = new Game();
        add(game);

        setVisible(true);
    }
}