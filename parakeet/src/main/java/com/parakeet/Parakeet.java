package com.parakeet;
import javax.swing.SwingUtilities;

public class Parakeet {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ParakeetLoginUI window = new ParakeetLoginUI();
            window.setVisible(true);
        });
    }
}
