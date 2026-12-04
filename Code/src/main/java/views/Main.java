package views;

import controllers.RegexConverter;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Regex DFA Visualizer");

        SwingUtilities.invokeLater(() -> {
            Theme.install();
            MainWindow window = new MainWindow(new RegexConverter());
            window.setVisible(true);
        });
    }
}
