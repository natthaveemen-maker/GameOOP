import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class Enemy {
    public int x = 800, y = 330, hp = 5, maxHp = 5, size = 150;
    public boolean alive = true;
    public String state = "WALK";
    public String direction = "LEFT";
    private long lastAttackTime = 0;

    private BufferedImage[] idleFrames, walkFrames, attackFrames, hurtFrames, deadFrames;
    private int frameIndex = 0, frameDelay = 0;

    public Enemy() {
        // ✅ หมาป่า: ใช้ไฟล์แยก (Attack_1.png, ฯลฯ)
        // จำนวนเฟรม: Idle 8, Walk 8, Attack 3, Hurt 1, Dead 1
        loadEnemyAssets("Wolf\\Black_Werewolf\\", 8, 8, 3, 1, 1);
    }

    public void setupAsBoss(String folder, int idle, int walk, int atk, int hurt, int dead, int hp, int size, int yPos) {
        this.hp = hp; this.maxHp = hp; this.size = size;
        this.y = yPos;
        loadEnemyAssets(folder, idle, walk, atk, hurt, dead);
    }

    private void loadEnemyAssets(String folder, int idle, int walk, int atk, int hurt, int dead) {
        try {
            String path = "D:\\Who let him cook!!\\Game Pixel\\" + folder;
            // โหลด Assets ตามจำนวนเฟรมที่กำหนด
            idleFrames = loadSprites(path + "Idle", idle);
            walkFrames = loadSprites(path + "Walk", walk);
            attackFrames = loadSprites(path + "Attack", atk);
            hurtFrames = loadSprites(path + "Hurt", hurt);
            deadFrames = loadSprites(path + "Dead", dead);
        } catch (Exception e) { System.out.println("❌ Load Error: " + e.getMessage()); }
    }

    private BufferedImage[] loadSprites(String path, int count) throws Exception {
        BufferedImage[] frames = new BufferedImage[count];
        String cleanPath = path.replace(".png", "");
        File singleFile = new File(cleanPath + ".png");

        // ✅ กรณีที่ 1: เป็น Spritesheet แผ่นเดียว (เหมือนบอส Minotaur)
        if (singleFile.exists()) {
            BufferedImage sheet = ImageIO.read(singleFile);
            int w = sheet.getWidth() / count;
            int h = sheet.getHeight();
            for (int i = 0; i < count; i++) {
                frames[i] = sheet.getSubimage(i * w, 0, w, h);
            }
        }
        // ✅ กรณีที่ 2: เป็นไฟล์แยกหลายใบ (เหมือนหมาป่า)
        else {
            for (int i = 0; i < count; i++) {
                File f = new File(cleanPath + "_" + (i + 1) + ".png");
                if (f.exists()) frames[i] = ImageIO.read(f);
                else if (i == 0 && new File(cleanPath + ".png").exists()) frames[i] = ImageIO.read(new File(cleanPath + ".png"));
            }
        }
        return frames;
    }

    public void update(Players player) {
        if (!alive) {
            if (!state.equals("DEAD")) { state = "DEAD"; frameIndex = 0; }
            updateAnimation(deadFrames, false);
            return;
        }

        double distanceX = Math.abs((player.x + 48) - (this.x + size / 2));
        direction = (player.x < this.x) ? "LEFT" : "RIGHT";

        // สถานะโดนโจมตี
        if (state.equals("HURT")) {
            updateAnimation(hurtFrames, false);
            if (frameIndex >= (hurtFrames != null ? hurtFrames.length - 1 : 0)) state = "WALK";
            return;
        }

        // ระบบโจมตี
        if (distanceX < 110) {
            if (!state.equals("ATTACK")) { state = "ATTACK"; frameIndex = 0; }
            updateAnimation(attackFrames, true);

            // เช็คดาเมจที่เฟรมกลางของการโจมตี
            if (attackFrames != null && frameIndex == attackFrames.length / 2 && System.currentTimeMillis() - lastAttackTime > 1200) {
                if (player.y > 300) player.takeDamage();
                lastAttackTime = System.currentTimeMillis();
            }
        } else {
            state = "WALK";
            // ✅ หมาป่าจะวิ่งเร็วกว่าบอส (ถ้า HP น้อยคือลูกน้อง)
            int moveSpeed = (maxHp <= 5) ? 4 : 2;
            if (player.x < this.x) x -= moveSpeed; else x += moveSpeed;

            // ปรับความเร็วขาตามสปีดการวิ่ง
            updateAnimation(walkFrames, true, (maxHp <= 5 ? 4 : 7));
        }
    }

    private void updateAnimation(BufferedImage[] frames, boolean loop) {
        updateAnimation(frames, loop, 6);
    }

    private void updateAnimation(BufferedImage[] frames, boolean loop, int delay) {
        if (frames == null || frames.length == 0) return;
        frameDelay++;
        if (frameDelay >= delay) {
            if (loop) frameIndex = (frameIndex + 1) % frames.length;
            else if (frameIndex < frames.length - 1) frameIndex++;
            frameDelay = 0;
        }
    }

    public void takeDamage() {
        if (hp > 0) {
            hp--;
            state = "HURT";
            frameIndex = 0;
            if (hp <= 0) { alive = false; state = "DEAD"; frameIndex = 0; }
        }
    }

    public void draw(Graphics g) {
        BufferedImage[] current = idleFrames;
        if (state.equals("WALK")) current = walkFrames;
        if (state.equals("ATTACK")) current = attackFrames;
        if (state.equals("HURT")) current = hurtFrames;
        if (state.equals("DEAD")) current = deadFrames;

        if (current != null && frameIndex < current.length && current[frameIndex] != null) {
            if (direction.equals("RIGHT")) g.drawImage(current[frameIndex], x + size, y, -size, size, null);
            else g.drawImage(current[frameIndex], x, y, size, size, null);
        }

        // หลอดเลือด (เฉพาะบอสที่มี HP เยอะ)
        if (alive && maxHp >= 10) {
            g.setColor(Color.RED);
            g.fillRect(x + 10, y - 25, size - 20, 10);
            g.setColor(Color.GREEN);
            g.fillRect(x + 10, y - 25, (int)((size - 20) * ((double)hp/maxHp)), 10);
        }
    }
}