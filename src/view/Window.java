package view;

import javax.swing.*;

public class Window extends JFrame {

    private final Panel panel;

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("PGRF1 2024/2027");

        panel = new Panel(width, height);
        add(panel);
        pack();

        panel.setFocusable(true);
        panel.setFocusTraversalKeysEnabled(false);
        setVisible(true);
        panel.requestFocusInWindow();
    }

    public Panel getPanel() {
        return panel;
    }
}
