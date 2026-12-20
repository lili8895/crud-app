package com.example.crud.ui;

import com.example.crud.model.Item;
import com.example.crud.service.ItemService;

import javax.swing.*;
import java.awt.*;

public class ItemDialog extends JDialog {
    private final ItemService service;
    private final Item existing;
    private final JTextField nameField = new JTextField(30);
    private final JTextArea descArea = new JTextArea(5, 30);
    private boolean saved = false;

    public ItemDialog(Frame owner, String title, Item existing, ItemService service) {
        super(owner, title, true);
        this.existing = existing;
        this.service = service;
        initUI();
        if (existing != null) {
            nameField.setText(existing.getName());
            descArea.setText(existing.getDescription());
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0;
        form.add(new JLabel("Название (3-50):"), g);
        g.gridx = 1;
        form.add(nameField, g);

        g.gridx = 0; g.gridy = 1;
        form.add(new JLabel("Описание (до 255):"), g);
        g.gridx = 1;
        form.add(new JScrollPane(descArea), g);

        panel.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save = new JButton("Сохранить");
        JButton cancel = new JButton("Отмена");
        buttons.add(save);
        buttons.add(cancel);
        panel.add(buttons, BorderLayout.SOUTH);

        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        setContentPane(panel);
    }

    private void onSave() {
        try {
            String name = nameField.getText();
            String desc = descArea.getText();
            if (existing == null) {
                service.create(name, desc);
            } else {
                service.update(existing.getId(), name, desc);
            }
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Ошибка валидации", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}