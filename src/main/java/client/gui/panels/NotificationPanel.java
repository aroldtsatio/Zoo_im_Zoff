package client.gui.panels;

import javax.swing.*;
import java.awt.*;

public class NotificationPanel {

    // Gemini
    public static void showMessage(JPanel screen, String message, String status) {
        // 1. Get the RootPane (the top-level container of the window)
        JRootPane root = SwingUtilities.getRootPane(screen);
        if (root == null) return; // Safety check

        // 2. Create the notification panel
        JPanel notification = new JPanel(new BorderLayout());
        notification.setBackground(new Color(0, 102, 204)); // Royal Blue
        notification.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.DARK_GRAY));

        // 3. Style the text
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        notification.add(label, BorderLayout.CENTER);

        // 4. Position and Size (Using the RootPane's width)
        // We place it at (0,0) of the WINDOW, with the window's width and 35px height
        notification.setBounds(0, 0, root.getWidth(), 35);

        // 5. Add to the POPUP_LAYER of the LayeredPane
        // This allows it to float over EVERYTHING (buttons, layouts, etc.)
        JLayeredPane layeredPane = root.getLayeredPane();
        layeredPane.add(notification, JLayeredPane.POPUP_LAYER);

        // 6. Force visual update
        layeredPane.revalidate();
        layeredPane.repaint();

        // 7. Timer to remove it
        Timer timer = new Timer(3000, e -> {
            layeredPane.remove(notification);
            // Important: Repaint the specific area where the notification was
            layeredPane.repaint(notification.getBounds());
        });
        timer.setRepeats(false);
        timer.start();
    }
}

