package com.foodwaste.gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Contains custom UI components and styling utilities for the application.
 * Satisfies the "Use Rich Aesthetics" and "Modern Web/App design" guidelines for Swing.
 */
public class CustomComponents {

    public static final Color PRIMARY_COLOR = new Color(46, 125, 50);   // Eco Green (#2E7D32)
    public static final Color ACCENT_COLOR = new Color(0, 121, 107);    // Deep Teal (#00796B)
    public static final Color BG_LIGHT = new Color(245, 246, 248);      // Sleek Light Gray (#F5F6F8)
    public static final Color TEXT_DARK = new Color(32, 33, 36);        // Google Dark (#202124)
    public static final Color TEXT_MUTED = new Color(95, 99, 104);      // Google Gray (#5F6368)
    public static final Color CARD_BG = Color.WHITE;
    public static final Color PENDING_COLOR = new Color(244, 180, 0);   // Google Amber
    public static final Color SUCCESS_COLOR = new Color(15, 157, 88);   // Google Green

    public static Font createFont(String name, int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /**
     * A modern custom button with rounded corners and hover effects.
     */
    public static class RoundedButton extends JButton {
        private Color normalColor = PRIMARY_COLOR;
        private Color hoverColor = PRIMARY_COLOR.brighter();
        private Color activeColor = PRIMARY_COLOR.darker();
        private int cornerRadius = 10;

        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(createFont("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverColor);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalColor);
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    setBackground(activeColor);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    setBackground(hoverColor);
                }
            });
            setBackground(normalColor);
        }

        public RoundedButton(String text, Color baseColor) {
            this(text);
            this.normalColor = baseColor;
            this.hoverColor = baseColor.brighter();
            this.activeColor = baseColor.darker();
            setBackground(baseColor);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A modern text field with rounded corners, custom padding, and border highlight.
     */
    public static class RoundedTextField extends JTextField {
        private int cornerRadius = 10;
        private Color borderColor = new Color(218, 220, 224);
        private Color focusBorderColor = PRIMARY_COLOR;

        public RoundedTextField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setFont(createFont("Segoe UI", Font.PLAIN, 14));
            setForeground(TEXT_DARK);

            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    borderColor = focusBorderColor;
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    borderColor = new Color(218, 220, 224);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));
            g2.dispose();
        }
    }

    /**
     * A modern password field with rounded corners.
     */
    public static class RoundedPasswordField extends JPasswordField {
        private int cornerRadius = 10;
        private Color borderColor = new Color(218, 220, 224);
        private Color focusBorderColor = PRIMARY_COLOR;

        public RoundedPasswordField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setFont(createFont("Segoe UI", Font.PLAIN, 14));
            setForeground(TEXT_DARK);

            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    borderColor = focusBorderColor;
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    borderColor = new Color(218, 220, 224);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));
            g2.dispose();
        }
    }

    /**
     * Custom rounded card panel for dashboard metrics.
     */
    public static class CardPanel extends JPanel {
        private int cornerRadius = 15;
        private Color shadowColor = new Color(0, 0, 0, 15);

        public CardPanel() {
            setOpaque(false);
            setBackground(CARD_BG);
            setBorder(new EmptyBorder(15, 15, 15, 15));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw subtle drop shadow
            g2.setColor(shadowColor);
            g2.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, cornerRadius, cornerRadius));
            
            // Draw background card
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));
            
            // Draw fine border
            g2.setColor(new Color(230, 235, 240));
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));
            
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Styles JTables to look clean and modern.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(230, 235, 240));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(232, 245, 233));
        table.setSelectionForeground(PRIMARY_COLOR);
        
        // Style Header
        JTableHeader header = table.getTableHeader();
        header.setFont(createFont("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(245, 247, 250));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(100, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(218, 220, 224)));
        
        // Center alignment renderer for headers
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // Custom Cell Renderer for cells
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                
                // Status rendering highlight
                if (col == 2 || col == 3) { // Status column check
                    String val = String.valueOf(value);
                    if ("PENDING".equals(val) || "ACCEPTED".equals(val)) {
                        c.setForeground(PENDING_COLOR.darker());
                        setFont(createFont("Segoe UI", Font.BOLD, 12));
                    } else if ("DELIVERED".equals(val)) {
                        c.setForeground(SUCCESS_COLOR.darker());
                        setFont(createFont("Segoe UI", Font.BOLD, 12));
                    } else {
                        c.setForeground(TEXT_DARK);
                        setFont(createFont("Segoe UI", Font.PLAIN, 13));
                    }
                } else {
                    c.setForeground(TEXT_DARK);
                    setFont(createFont("Segoe UI", Font.PLAIN, 13));
                }
                
                if (isSelected) {
                    c.setBackground(new Color(232, 245, 233));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 252));
                }
                return c;
            }
        });
    }
}
