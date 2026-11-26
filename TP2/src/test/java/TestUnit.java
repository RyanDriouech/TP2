import com.example.tp2.Hitbox;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestUnit {
    public static void main(String[] args) {
        testHitboxes();
    }

    public static void testRotations() {
        double x = 2, y = -0.8, angle = -30;
        double x2 = UtilitairesDessins.rotateShape(x, y, angle).getX(), y2 = UtilitairesDessins.rotateShape(x, y, angle).getY();
        UtilitairesDessins.rotateShape(x2, y2, -angle);
    }

    public static void testHitboxes() {
        Hitbox hitbox = new Hitbox(new double[]{30, 50, 50, 50}, new double[]{30, 30, 50, 50});
        Hitbox hitbox2 = new Hitbox(new double[]{20, 40, 40, 20}, new double[]{20, 20, 40, 40});
        Hitbox hitbox3 = new Hitbox(new double[]{39, 60, 80, 60}, new double[]{40, 30, 40, 50});
        Hitbox hitbox4 = new Hitbox(new double[]{20, 40, 60, 40}, new double[]{40, 20, 40, 60});
        Hitbox hitbox5 = new Hitbox(new double[]{49, 70, 80, 70}, new double[]{40, 30, 40, 50});
        System.out.println(hitbox.intersect(hitbox2));//true
        System.out.println(hitbox2.intersect(hitbox3));//true
        System.out.println(hitbox4.intersect(hitbox5));//false
        Hitbox hitbox6 = new Hitbox(100, 300, 200, 400, 0);
        //Hitbox hitboxCrash = new Hitbox(new double[]{0, 10, 10}, new double[]{10, 10, 0, 0});
    }
}
