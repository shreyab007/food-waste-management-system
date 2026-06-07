package com.foodwaste;

import com.formdev.flatlaf.FlatLightLaf;
import com.foodwaste.gui.LoginFrame;
import javax.swing.*;

/**
 * System Entry Point.
 * Demonstrates Exception Handling and GUI execution.
 */
public class Main {
    public static void main(String[] args) {
        // Set up FlatLaf modern Look & Feel
        try {
            // Setup FlatLightLaf
            FlatLightLaf.setup();
            
            // Customize FlatLaf defaults for a unified styling theme
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.showButtons", true);
            UIManager.put("ScrollBar.width", 12);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("TabbedPane.tabHeight", 40);
            
        } catch (Throwable e) {
            System.err.println("Could not load FlatLaf Look & Feel. Falling back to System Default: " + e.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Failed to load System Look & Feel fallback: " + ex.getMessage());
            }
        }

        // Run GUI thread
        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            } catch (Exception e) {
                System.err.println("Application failed to launch GUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
