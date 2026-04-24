package com.example.crm.gui;

import com.example.crm.model.Inventory;
import javax.swing.*;
import java.awt.*;

public class InventoryDialog extends JDialog {
    private final JTextField addressF = new JTextField(20);
    private final JTextField roomNumberF = new JTextField(20);
    private final JTextField inventoryNumberF = new JTextField(20);
    private final JTextField nameF = new JTextField(20);
    private final JTextField serialNumberF = new JTextField(20);
    private final JTextField commentF = new JTextField(20);

    private boolean confirmed = false;
    private Inventory inventory;

    public InventoryDialog(Frame parent, Inventory inventory) {
        super(parent, inventory == null ? "Додати інвентар" : "Редагування інвентарю", true);
        this.inventory = inventory;

        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        if (inventory != null) {
            addressF.setText(inventory.getAddress());
            roomNumberF.setText(inventory.getRoomNumber());
            inventoryNumberF.setText(inventory.getInventoryNumber());
            nameF.setText(inventory.getName());
            serialNumberF.setText(inventory.getSerialNumber());
            commentF.setText(inventory.getComment());
        }

        formPanel.add(new JLabel("Адреса:")); formPanel.add(addressF);
        formPanel.add(new JLabel("Номер аудиторії:")); formPanel.add(roomNumberF);
        formPanel.add(new JLabel("Інвентарний №:")); formPanel.add(inventoryNumberF);
        formPanel.add(new JLabel("Найменування:")); formPanel.add(nameF);
        formPanel.add(new JLabel("Серія/номер:")); formPanel.add(serialNumberF);
        formPanel.add(new JLabel("Коментар:")); formPanel.add(commentF);

        JButton saveBtn = new JButton("Зберегти");
        saveBtn.addActionListener(e -> {
            if (validateInput()) {
                saveData();
                confirmed = true;
                dispose();
            }
        });

        add(formPanel, BorderLayout.CENTER);
        add(saveBtn, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private boolean validateInput() {
        if (nameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Найменування є обов'язковим полем!");
            return false;
        }
        return true;
    }

    private void saveData() {
        if (inventory == null) inventory = new Inventory();
        inventory.setAddress(addressF.getText().trim());
        inventory.setRoomNumber(roomNumberF.getText().trim());
        inventory.setInventoryNumber(inventoryNumberF.getText().trim());
        inventory.setName(nameF.getText().trim());
        inventory.setSerialNumber(serialNumberF.getText().trim());
        inventory.setComment(commentF.getText().trim());
    }

    public boolean isConfirmed() { return confirmed; }
    public Inventory getInventory() { return inventory; }
}