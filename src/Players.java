import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

// ✅ 1. Inheritance: สืบทอดคุณสมบัติมาจาก Entity
public class Players extends Entity {

    // ✅ 2. Encapsulation: ตัวแปรเฉพาะของ Player
    // (ใช้ public/private ตามความเหมาะสม แต่ตัวแปรหลัก x, y, hp อยู่ใน Entity แล้ว)
    public int ammo = 6;
    public boolean jumping = false, moving = false, aimingUp = false, shooting = false, isReloading = false;
    public double velocityY = 0;

    private int frameIndex = 0, frameDelay = 0;
    private long lastReloadTime = 0;

    private BufferedImage[] idleFrames, runFrames, shootFrames, lookupFrames, gunTopFrames;
    public BufferedImage portrait;

    public Players() {
        // กำหนดค่าเริ่มต้น (เรียกใช้ตัวแปรที่สืบทอดมาจาก Entity)
        this.x = 100;
        this.y = 350;
        this.hp = 3;
        this.maxHp = 3;
        this.size = 96;
        this.direction = "RIGHT";

        try {
            String path = "D:\\Who let him cook!!\\Game Pixel\\Sheet\\";
            idleFrames = loadSprites(path + "IDE.png", 4);
            runFrames = loadSprites(path + "WALK.png", 6);
            shootFrames = loadSprites(path + "GUNSHOOT.png", 4);
            lookupFrames = loadSprites(path + "LOOKUP.png", 1);
            gunTopFrames = loadSprites(path + "GUNTOP.png", 4);
            portrait = ImageIO.read(new File(path + "Croc.png"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private BufferedImage[] loadSprites(String path, int count) throws Exception {
        BufferedImage sheet = ImageIO.read(new File(path));
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) frames[i] = sheet.getSubimage(i * size, 0, size, size);
        return frames;
    }

    // ✅ 3. Overriding: เขียนทับเมธอด update ของ Entity
    @Override
    public void update() {
        if (isReloading && System.currentTimeMillis() - lastReloadTime >= 2000) {
            ammo = 6;
            isReloading = false;
        }

        y += velocityY;
        velocityY += 1; // แรงโน้มถ่วง

        if (y >= 350) {
            y = 350;
            jumping = false;
            velocityY = 0;
        }

        updateAnimation();
    }

    private void updateAnimation() {
        frameDelay++;
        if (frameDelay >= 5) {
            if (shooting) {
                frameIndex++;
                if (frameIndex >= (aimingUp ? gunTopFrames.length : shootFrames.length)) {
                    shooting = false;
                    frameIndex = 0;
                }
            } else if (moving) {
                frameIndex = (frameIndex + 1) % runFrames.length;
            } else {
                frameIndex = (frameIndex + 1) % idleFrames.length;
            }
            frameDelay = 0;
        }
    }

    public void startManualReload() {
        if (ammo < 6 && !isReloading) {
            isReloading = true;
            lastReloadTime = System.currentTimeMillis();
        }
    }

    public Bullet shoot() {
        if (ammo > 0 && !isReloading) {
            ammo--;
            shooting = true;
            frameIndex = 0;
            if (ammo <= 0) startManualReload();
            int startX = (direction.equals("RIGHT")) ? x + 65 : x + 10;
            return new Bullet(startX, y + 45, aimingUp ? "UP" : direction);
        }
        return null;
    }

    public void moveLeft() { x -= 5; direction = "LEFT"; moving = true; }
    public void moveRight() { x += 5; direction = "RIGHT"; moving = true; }
    public void jump() { if (!jumping) { velocityY = -20; jumping = true; } }
    public void stop() { moving = false; }

    // ✅ 4. Overriding: เขียนทับเมธอด draw ของ Entity
    @Override
    public void draw(Graphics g) {
        BufferedImage img;
        if (shooting) img = aimingUp ? gunTopFrames[frameIndex % gunTopFrames.length] : shootFrames[frameIndex % shootFrames.length];
        else if (aimingUp) img = lookupFrames[0];
        else if (moving) img = runFrames[frameIndex % runFrames.length];
        else img = idleFrames[frameIndex % idleFrames.length];

        if (direction.equals("LEFT")) {
            g.drawImage(img, x + size, y, -size, size, null);
        } else {
            g.drawImage(img, x, y, size, size, null);
        }
    }
}