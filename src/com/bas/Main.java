package com.bas;

import com.bas.config.DatabaseConfig;
import com.bas.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.util.Map;

/**
 * Main Entry Point for Bookshop Automation Software (BAS).
 * Department of Computer Science & Engineering, Software Engineering Lab (ESC-591).
 */
public class Main {

    public static void main(String[] args) {
        // Enable anti-aliasing for text across Swing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // One consistent modern look on every PC (cross-platform L&F + custom theme + bundled fonts)
        com.bas.ui.components.Theme.install();

        SwingUtilities.invokeLater(() -> {
            com.bas.ui.SplashScreen splash = new com.bas.ui.SplashScreen();
            splash.setVisible(true);
            splash.start(2400);
            new Thread(() -> {
                // Initialize SQLite Database schema & initial demo records
                System.out.println("Initializing Bookshop SQLite Database...");
                DatabaseConfig.initializeDatabase();
                System.out.println("Database initialization completed.");
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException ignored) {
                }
                SwingUtilities.invokeLater(() -> {
                    splash.dispose();
                    new LoginFrame().setVisible(true);
                });
            }, "bas-startup").start();
        });
    }
}
