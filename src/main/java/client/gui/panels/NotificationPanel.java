package client.gui.panels;

import javax.swing.*;
import java.awt.*;

import client.gui.UIConfig;

public class NotificationPanel {

    // Gemini
    public static void showMessage(JPanel screen, String message) {
        // 1. Get RootPane to overlay on top of everything
        JRootPane root = SwingUtilities.getRootPane(screen);
        if (root == null) return;

        // 2. Define colors (Green contrasts well with Dark Blue)
        Color notifColor = new Color(54, 156, 255); // Emerald Green
        Color textColor = Color.WHITE;

        // 3. Create the Notification Panel
        JPanel notification = new JPanel(new BorderLayout());
        notification.setBackground(notifColor);
        // Subtle shadow border at the bottom
        notification.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 100, 50)));

        // 4. Position: Top of window, full width, 50px height
        notification.setBounds(0, 0, root.getWidth(), 50);

        // 5. Message Label
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setForeground(textColor);
        label.setFont(UIConfig.MAIN_FONT.deriveFont(Font.BOLD, 14f)); // Slightly larger font
        notification.add(label, BorderLayout.CENTER);

        // 6. Close Button (X)
        JButton closeBtn = new JButton("✕");
        closeBtn.setForeground(textColor);
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        closeBtn.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15)); // Padding
        closeBtn.setContentAreaFilled(false); // Make transparent
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add simple hover effect
        closeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                closeBtn.setForeground(new Color(220, 220, 220)); // Light gray on hover
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                closeBtn.setForeground(textColor);
            }
        });

        notification.add(closeBtn, BorderLayout.EAST);

        // 7. Add to LayeredPane (POPUP_LAYER)
        JLayeredPane layeredPane = root.getLayeredPane();
        layeredPane.add(notification, JLayeredPane.POPUP_LAYER);

        // 8. Animation / Timer Logic
        Timer timer = new Timer(5000, null); // Increased duration to 5s since it's bigger

        // Logic to remove notification
        Runnable closeAction = () -> {
            timer.stop();
            layeredPane.remove(notification);
            layeredPane.repaint(notification.getBounds());
        };

        // Close on button click
        closeBtn.addActionListener(e -> closeAction.run());

        // Close on timer
        timer.addActionListener(e -> closeAction.run());

        timer.setRepeats(false);
        timer.start();

        // 9. Visual Refresh
        layeredPane.revalidate();
        layeredPane.repaint();
    }}

