package com.crs.ui;

import com.crs.controller.RegistrationController;
import com.crs.controller.Response;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** A three-field form, used for both Add Student and Add Course. */
class FormPanel extends BasePanel {
    private static final long serialVersionUID = 1L;
    private final JTextField[] fields = new JTextField[3];

    FormPanel(MainFrame frame, RegistrationController controller, String title, String subtitle,
              String[] labels, Function<String[], Response> save) {
        super(frame, controller, title, subtitle);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        for (int i = 0; i < fields.length; i++) {
            fields[i] = Theme.field(28);
            form.add(Theme.label(labels[i], Font.BOLD, 13, Theme.TEXT));
            form.add(fields[i]);
        }
        form.add(row(Theme.button("Save", Theme.ACCENT, e -> {
            Response result = save.apply(new String[]{
                    fields[0].getText(), fields[1].getText(), fields[2].getText()});
            frame.showMessage(result);
            if (result.ok) clear();
        }), Theme.button("Clear", Theme.MUTED, e -> clear())));
        JPanel left = row(form);
        add(left, BorderLayout.CENTER);
    }

    private void clear() {
        for (JTextField field : fields) field.setText("");
    }

    @Override void refresh() { }
}
