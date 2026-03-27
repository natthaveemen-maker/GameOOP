import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.ArrayList;
import javax.sound.sampled.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    enum State { START, PLAYING, GAMEOVER, COMPLETED }
    State gameState = State.START;

    Players player = new Players();
    Enemy enemy = new Enemy();
    Enemy minotaur = new Enemy();
    ArrayList<Bullet> bullets = new ArrayList<>();
    Timer timer = new Timer(16, this);

    BufferedImage bgBar, bgTown, bgTown2, bgPress;
    boolean left, right, inCutscene = true;
    int currentStage = 1, dialogueIndex = 0, score = 0;
    String[] dialogue = {"Hmph... duty calls again, I s'pose.", "Why’s it always gotta show up 'fore I’ve emptied my glass?", "Well... let’s ride!"};

    Clip bgmClip;
    String currentMusic = "";
    String musicPath = "D:\\Who let him cook!!\\Game Pixel\\Music\\";

    public GamePanel() {
        setFocusable(true);
        addKeyListener(this);
        loadAssets();
        minotaur.setupAsBoss("Cow\\Minotaur_1\\", 5, 8, 7, 3, 5, 18, 250, 230);

        // เริ่มเกมด้วยเพลง The Chain และเบาเสียงลง
        playMusic("The Chain.wav");
        timer.start();
    }

    private void loadAssets() {
        try {
            String p = "D:\\Who let him cook!!\\Game Pixel\\Bg\\";
            bgBar = ImageIO.read(new File(p + "Bar.png"));
            bgTown = ImageIO.read(new File(p + "Town.png"));
            bgTown2 = ImageIO.read(new File(p + "Town2.png"));
            bgPress = ImageIO.read(new File(p + "Press.png"));
        } catch (Exception e) { System.out.println("Image Error: " + e.getMessage()); }
    }

    public void playMusic(String fileName) {
        if (currentMusic.equals(fileName)) return;
        try {
            if (bgmClip != null) { bgmClip.stop(); bgmClip.close(); }
            File f = new File(musicPath + fileName);
            if (f.exists()) {
                AudioInputStream as = AudioSystem.getAudioInputStream(f);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(as);

                // ปรับระดับเสียงให้เบาลง (Volume Control)
                FloatControl gainControl = (FloatControl) bgmClip.getControl(FloatControl.Type.MASTER_GAIN);
                gainControl.setValue(-15.0f); // ลดลง 15 เดซิเบล (ประมาณ 20-30% ของความดังปกติ)

                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                bgmClip.start();
                currentMusic = fileName;
            }
        } catch (Exception e) { System.out.println("Music Error: " + e.getMessage()); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState != State.PLAYING || inCutscene) { repaint(); return; }

        player.update();

        if (currentStage == 3) {
            if (player.x + 50 > 350 && player.x < 600 && player.y + 96 <= 260 && player.velocityY > 0) {
                player.y = 250 - 96; player.jumping = false; player.velocityY = 0;
            }
        }

        if (left) player.moveLeft(); if (right) player.moveRight();

        if (currentStage == 1 && player.x > 900) {
            currentStage = 2; player.x = 50; playMusic("Rush.wav");
        } else if (currentStage == 2 && !enemy.alive && player.x > 900) {
            currentStage = 3; player.x = 50; playMusic("Tank!.wav");
        } else if (currentStage == 3 && !minotaur.alive && player.x > 900) {
            gameState = State.COMPLETED; if(bgmClip != null) bgmClip.stop();
        }

        if (currentStage == 2) updateCombat(enemy);
        if (currentStage == 3) updateCombat(minotaur);
        if (player.hp <= 0) { gameState = State.GAMEOVER; if(bgmClip != null) bgmClip.stop(); }
        repaint();
    }

    private void updateCombat(Enemy target) {
        target.update(player); // ✅ แก้เป็นส่ง object player ทั้งหมดเพื่อให้มอนสเตอร์เช็คระยะโจมตีได้
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            if (b == null) continue;
            b.update();
            // ใน GamePanel.java ตรงฟังก์ชัน updateCombat
            Rectangle tr = new Rectangle(target.x + 10, target.y, target.size - 20, target.size);
            if (target.alive && new Rectangle(b.x, b.y, 15, 15).intersects(tr)) {
                target.takeDamage();
                bullets.remove(i);
                // ... logic คะแนน ...

                if (!target.alive) score += (currentStage == 3) ? 1000 : 100;
            } else if (b.x > 1000 || b.x < -50) bullets.remove(i);
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gameState == State.START) {
            if (bgPress != null) g.drawImage(bgPress, 0, 0, 960, 540, null);
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 25));
            g.drawString("PRESS ANY KEY TO START", 320, 480);
            return;
        }

        BufferedImage bg = (currentStage == 1) ? bgBar : (currentStage == 2) ? bgTown : bgTown2;
        if (bg != null) g.drawImage(bg, 0, 0, 960, 540, null);

        if (currentStage == 3) {
            g.setColor(new Color(139, 69, 19)); g.fillRect(350, 250, 250, 20);
            g.setColor(Color.WHITE); g.drawRect(350, 250, 250, 20);
        }

        if (currentStage == 2) enemy.draw(g);
        if (currentStage == 3) minotaur.draw(g);
        player.draw(g);
        for (Bullet b : bullets) if(b != null) b.draw(g);

        drawUI(g);
        if (inCutscene) drawCutscene(g);
        if (gameState == State.GAMEOVER) drawEndScreen(g, "GAME OVER", Color.RED);
        if (gameState == State.COMPLETED) drawEndScreen(g, "MISSION COMPLETE", Color.YELLOW);
    }

    private void drawUI(Graphics g) {
        // วาดเลือด
        g.setColor(Color.RED); for (int i = 0; i < player.hp; i++) g.fillRect(25 + (i * 50), 25, 40, 20);

        // วาดคะแนน
        g.setColor(Color.YELLOW); g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("SCORE: " + score, 820, 45);

        // ✅ วาดสถานะกระสุนและการโหลด (RELOADING)
        g.setFont(new Font("Arial", Font.BOLD, 18));
        if (player.isReloading) {
            g.setColor(Color.ORANGE);
            g.drawString("AMMO: RELOADING...", 25, 75);
        } else {
            g.setColor(Color.WHITE);
            g.drawString("AMMO: " + player.ammo, 25, 75);
        }
    }

    private void drawCutscene(Graphics g) {
        g.setColor(new Color(0,0,0,180)); g.fillRect(50, 350, 860, 150);
        g.setColor(Color.WHITE); g.setFont(new Font("Tahoma", Font.PLAIN, 18));
        g.drawString(dialogue[dialogueIndex], 220, 420);
        if (player.portrait != null) g.drawImage(player.portrait, 70, 360, 120, 120, null);
    }

    private void drawEndScreen(Graphics g, String title, Color color) {
        g.setColor(new Color(0,0,0,200)); g.fillRect(0,0,960,540);
        g.setColor(color); g.setFont(new Font("Arial", Font.BOLD, 60));
        g.drawString(title, 300, 250);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Final Score: " + score, 420, 300);
        g.drawString("Press 'R' to Restart | 'Esc' to Exit", 330, 350);
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_ESCAPE) System.exit(0);

        if (gameState == State.START) {
            gameState = State.PLAYING;
            playMusic("Cat Blues.wav"); // เข้าเกมเปลี่ยนเป็นเพลง Cat Blues และเสียงเบาลงตามที่ตั้งไว้
            return;
        }

        if (inCutscene && k == KeyEvent.VK_ENTER) {
            dialogueIndex++; if(dialogueIndex >= dialogue.length) inCutscene = false; return;
        }

        if (k == KeyEvent.VK_LEFT) left = true; if (k == KeyEvent.VK_RIGHT) right = true;
        if (k == KeyEvent.VK_Z) player.aimingUp = true; if (k == KeyEvent.VK_SPACE) player.jump();
        if (k == KeyEvent.VK_C) player.startManualReload();
        if (k == KeyEvent.VK_X) { Bullet b = player.shoot(); if(b != null) bullets.add(b); }

        if ((gameState == State.GAMEOVER || gameState == State.COMPLETED) && k == KeyEvent.VK_R) restartGame();
    }

    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT) left = false; if (k == KeyEvent.VK_RIGHT) right = false;
        if (k == KeyEvent.VK_Z) player.aimingUp = false; if (!left && !right) player.stop();
    }

    private void restartGame() {
        if (bgmClip != null) bgmClip.stop(); currentMusic = "";
        player = new Players(); enemy = new Enemy(); score = 0;
        minotaur = new Enemy(); minotaur.setupAsBoss("Cow\\Minotaur_1\\", 5, 8, 7, 3, 5, 18, 250, 230);
        bullets.clear(); currentStage = 1; gameState = State.PLAYING; inCutscene = true; dialogueIndex = 0;
        playMusic("Cat Blues.wav");
    }

    public void addNotify() { super.addNotify(); requestFocus(); }
    public void keyTyped(KeyEvent e) {}
}