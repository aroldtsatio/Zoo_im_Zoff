package client.gui.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class NotificationPanel {

    public static void showMessage(JPanel screen, String message, String status) {
        // Create a semi-transparent panel for the notification
        JPanel notification = new JPanel(new BorderLayout());
        notification.setBackground(new Color(255, 255, 204));
        notification.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        notification.setSize(screen.getWidth(), 40);

        // Add the message label
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        notification.add(label, BorderLayout.CENTER);

        // Position the notification at the top of the screen
        notification.setLocation(0, 0);

        // Add the notification to the screen
        screen.setLayout(null); // Use absolute positioning
        screen.add(notification);

        // Auto-hide after 3 seconds
        Timer timer = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                screen.remove(notification);
                screen.revalidate();
                screen.repaint();
            }
        });
        timer.setRepeats(false);
        timer.start();

        // Ensure the screen is updated
        screen.revalidate();
        screen.repaint();
    }
}

