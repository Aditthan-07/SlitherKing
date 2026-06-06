import java.awt.*;
import javax.swing.*;

public class SlitherKing {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Slither King");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(400, 400));
            frame.setSize(700, 700);

            GamePanel game = new GamePanel();
            frame.add(game);

            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);

            game.requestFocusInWindow();
        });
    }
}
