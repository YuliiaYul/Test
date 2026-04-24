package com.example.crm.gui;

import com.example.crm.model.GeneralFinance;
import com.example.crm.model.Discipline;
import com.example.crm.service.GeneralFinanceService;
import com.example.crm.service.StudentService;
import com.example.crm.service.DisciplineService;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;

public class GeneralFinanceDialog extends JDialog {
    private final JComboBox<String> studentCombo;
    private JFormattedTextField dateField;
    private JFormattedTextField timeField;
    private final JTextField amountField = new JTextField(20);
    private final JTextField payerField = new JTextField(20);
    private final JTextField referenceField = new JTextField(20);
    private final JTextArea commentArea = new JTextArea(3, 20);

    // Поля для вибору дисциплін (як у StudentDialog)
    private JComboBox<String> disciplineCombo;
    private final JTextField selectedDisciplinesF = new JTextField(20);

    private boolean confirmed = false;
    private GeneralFinance finance;

    public GeneralFinanceDialog(Frame parent, GeneralFinance finance,
                                StudentService studentService,
                                GeneralFinanceService financeService,
                                DisciplineService disciplineService) { // Додали сервіс дисциплін
        super(parent, finance == null ? "Реєстрація платежу" : "Редагування платежу", true);
        this.finance = finance;

        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Налаштовуємо випадаючий список учнів
        List<String> studentNames = studentService.getAll().stream()
                .map(s -> s.getLastName() + " " + s.getFirstName())
                .sorted()
                .toList();
        studentCombo = new JComboBox<>(studentNames.toArray(new String[0]));

        // 2. Налаштовуємо логіку дисциплін (КОПІЯ З STUDENTDIALOG)
        List<String> allDisciplineNames = disciplineService.getAll().stream()
                .map(Discipline::getName)
                .toList();
        disciplineCombo = new JComboBox<>(allDisciplineNames.toArray(new String[0]));

        JButton addDisciplineBtn = new JButton("+ Додати");
        addDisciplineBtn.addActionListener(e -> {
            String selected = (String) disciplineCombo.getSelectedItem();
            String currentText = selectedDisciplinesF.getText().trim();

            if (selected != null) {
                if (currentText.isEmpty()) {
                    selectedDisciplinesF.setText(selected);
                } else if (!currentText.contains(selected)) {
                    selectedDisciplinesF.setText(currentText + ", " + selected);
                }
            }
        });

        JButton clearBtn = new JButton("Очистити");
        clearBtn.addActionListener(e -> selectedDisciplinesF.setText(""));

        JPanel disciplineChoicePanel = new JPanel(new BorderLayout(5, 0));
        disciplineChoicePanel.add(disciplineCombo, BorderLayout.CENTER);
        disciplineChoicePanel.add(addDisciplineBtn, BorderLayout.EAST);

        // 3. Маски для дати та часу
        try {
            MaskFormatter dateMask = new MaskFormatter("##.##.##");
            dateMask.setPlaceholderCharacter('_');
            dateField = new JFormattedTextField(dateMask);

            MaskFormatter timeMask = new MaskFormatter("##.##");
            timeMask.setPlaceholderCharacter('_');
            timeField = new JFormattedTextField(timeMask);
        } catch (ParseException e) {
            dateField = new JFormattedTextField();
            timeField = new JFormattedTextField();
        }

        // Заповнюємо дані при редагуванні
        if (finance != null) {
            studentCombo.setSelectedItem(finance.getStudentName());
            dateField.setText(finance.getPaymentDate());
            timeField.setText(finance.getPaymentTime());
            amountField.setText(finance.getAmount() != null ? finance.getAmount().toString() : "");
            payerField.setText(finance.getPayerName());
            referenceField.setText(finance.getReferenceNumber());
            commentArea.setText(finance.getComment());
            selectedDisciplinesF.setText(finance.getDisciplenes()); // Назва поля з вашої моделі
        }

        // Додаємо компоненти в сітку
        formPanel.add(new JLabel("Учень:")); formPanel.add(studentCombo);

        // Блок дисциплін
        formPanel.add(new JLabel("Оберіть дисципліну:")); formPanel.add(disciplineChoicePanel);
        formPanel.add(new JLabel("Обрані дисципліни:")); formPanel.add(selectedDisciplinesF);
        formPanel.add(new JLabel("")); formPanel.add(clearBtn);

        formPanel.add(new JLabel("Дата (дд.мм.рр):")); formPanel.add(dateField);
        formPanel.add(new JLabel("Час (гг.хх):")); formPanel.add(timeField);
        formPanel.add(new JLabel("Сума (грн):")); formPanel.add(amountField);
        formPanel.add(new JLabel("Платник:")); formPanel.add(payerField);
        formPanel.add(new JLabel("№ довідки/кв:")); formPanel.add(referenceField);
        formPanel.add(new JLabel("Коментар:")); formPanel.add(new JScrollPane(commentArea));

        // Кнопка збереження
        JButton saveBtn = new JButton("Зберегти");
        saveBtn.setBackground(Color.WHITE);
        saveBtn.setOpaque(true);
        saveBtn.setBorderPainted(false); // Для коректного відображення кольору на Mac
        saveBtn.addActionListener(e -> {
            if (validateInput()) {
                saveData();
                confirmed = true;
                dispose();
            }
        });

        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(saveBtn, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private boolean validateInput() {
        if (amountField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введіть суму!");
            return false;
        }
        try {
            new BigDecimal(amountField.getText().trim().replace(",", "."));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Некоректний формат суми!");
            return false;
        }
        return true;
    }

    private void saveData() {
        if (finance == null) finance = new GeneralFinance();
        finance.setStudentName((String) studentCombo.getSelectedItem());
        finance.setPaymentDate(dateField.getText());
        finance.setPaymentTime(timeField.getText());
        finance.setAmount(new BigDecimal(amountField.getText().trim().replace(",", ".")));
        finance.setPayerName(payerField.getText().trim());
        finance.setReferenceNumber(referenceField.getText().trim());
        finance.setComment(commentArea.getText().trim());
        finance.setDisciplenes(selectedDisciplinesF.getText().trim()); // Зберігаємо список дисциплін
    }

    public boolean isConfirmed() { return confirmed; }
    public GeneralFinance getFinance() { return finance; }
}