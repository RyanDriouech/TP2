import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestUnit {
    //@Test
    //public void testRotations() {
    //    Assertions.assertEquals(UtilitairesDessins.rotateShape(2, 0.8, -21.8), new Point2D(2.08, 0.3));
    //}

    public static void main(String[] args) {
        double x = 2, y = -0.8, angle = -30;
        double x2 = UtilitairesDessins.rotateShape(x, y, angle).getX(), y2 = UtilitairesDessins.rotateShape(x, y, angle).getY();
        UtilitairesDessins.rotateShape(x2, y2, -angle);
    }
}
