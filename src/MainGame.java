import javax.swing.*;

public class MainGame {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Crocodile Boy - Run and Gun");
        GamePanel game = new GamePanel();

        // ปรับขนาดให้รองรับภาพพื้นหลัง 960x540
        frame.setSize(976, 580);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(game);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}