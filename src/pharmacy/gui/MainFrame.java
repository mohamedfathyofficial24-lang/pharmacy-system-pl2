package pharmacy.gui;

import javax.swing.*;
import pharmacy.model.Admin;
import pharmacy.model.Pharmacist;
import pharmacy.model.User;
import pharmacy.service.AuthService;

public class MainFrame extends JFrame {
    public MainFrame(AuthService authService) {
        setTitle("Pharmacy System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        User user = authService.getCurrentUser();

        if (user instanceof Pharmacist) {
            add(new MedicinePanel());
        } else if (user instanceof Admin) {
            //TODO
        }

        setSize(800, 600);
        setLocationRelativeTo(null);
    }
}