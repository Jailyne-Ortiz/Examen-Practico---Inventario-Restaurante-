package ec.restaurante;

import ec.restaurante.persistence.InventarioRepository;
import ec.restaurante.ui.InventarioFrame;
import javax.swing.*;
import java.awt.*;

public class App {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        InventarioRepository repo = new InventarioRepository();
        repo.inicializar();
        EventQueue.invokeLater(() -> new InventarioFrame(repo).setVisible(true));
    }
}
