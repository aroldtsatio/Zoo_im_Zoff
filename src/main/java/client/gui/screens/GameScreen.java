package client.gui.screens;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import client.gui.NavigationController;
import client.gui.UIConfig;

public abstract class GameScreen extends JPanel{
    protected final NavigationController controller;

    public GameScreen(NavigationController controller) {
        this.controller = controller;
    }

    // --- Theming Helper Methods ---

    protected JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UIConfig.MAIN_FONT);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setBackground(new Color(35, 125, 220));
        b.setForeground(Color.WHITE);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 36));
        return b;
    }

    protected JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UIConfig.MAIN_FONT);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 36));
        return b;
    }

    protected JLabel createLabel(String text, Font font) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(new Color(45, 55, 65));
        return l;
    }

    // --- Reusable Custom Components ---

    public static class GradientPanel extends JPanel {
        private final Color top, bottom;
        public GradientPanel(Color top, Color bottom) { 
            this.top = top; this.bottom = bottom; 
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    public static class RoundedPanel extends JPanel {
        private final int radius; 
        private final Color fill;
        public RoundedPanel(int radius, Color fill) { 
            this.radius = radius; 
            this.fill = fill; 
            setOpaque(false); 
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}