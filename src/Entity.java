import java.awt.*;

public abstract class Entity {
    // ✅ Encapsulation: ใช้ protected เพื่อให้คลาสลูก (Player/Enemy) เข้าถึงได้
    // แต่คลาสภายนอกต้องผ่าน Getter/Setter เท่านั้น
    protected int x, y, hp, maxHp, size;
    protected boolean alive = true;
    protected String direction = "RIGHT";

    // ✅ Abstract Methods: บังคับให้คลาสลูกต้องมีฟังก์ชัน update และ draw เป็นของตัวเอง
    public abstract void update();
    public abstract void draw(Graphics g);

    // ✅ Encapsulation: Getter สำหรับตัวแปรที่สำคัญ
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isAlive() { return alive; }
    public int getHp() { return hp; }

    // ✅ Common Logic: ฟังก์ชันร่วมที่ใช้เหมือนกันทุกตัว
    public void takeDamage() {
        if (hp > 0) hp--;
        if (hp <= 0) alive = false;
    }
}