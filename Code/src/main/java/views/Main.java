package views;

import controllers.RegexConverter;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        // En macOS el menú va en la barra superior del sistema
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Regex DFA Visualizer");

        SwingUtilities.invokeLater(() -> {
            Theme.install();
            MainWindow window = new MainWindow(new RegexConverter());
            window.setVisible(true);
        });
    }
}
