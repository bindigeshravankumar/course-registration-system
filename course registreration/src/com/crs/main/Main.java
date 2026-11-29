package com.crs.main;

import com.crs.controller.RegistrationController;
import com.crs.exception.RegistrationException;
import com.crs.repository.FileRepository;
import com.crs.service.RegistrationService;
import com.crs.ui.MainFrame;

import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starting point of the application. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // the default look is used instead
            }
            try {
                RegistrationService service =
                        new RegistrationService(new FileRepository(Paths.get("data")), true);
                new MainFrame(new RegistrationController(service)).setVisible(true);
            } catch (RegistrationException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Cannot start", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
