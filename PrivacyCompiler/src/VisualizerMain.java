import visualization.MainFrame;

import javax.swing.*;

/**
 * Main GUI Launcher entry point for Privacy Compiler Visualizer.
 * Initializes Swing LookAndFeel and launches MainFrame on the Event Dispatch Thread (EDT).
 */
public class VisualizerMain {
    public static void main(String[] args) {
        // Set System Look & Feel if available
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
