package com.example.crm.gui;

import com.example.crm.model.Discipline;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class DisciplineDialog extends JDialog {
    private final JTextField nameField = new JTextField(20);
    private final JTextArea contentArea = new JTextArea(3, 20);
    private final JTextField durationField = new JTextField(10);
    private final JTextField singleCostField = new JTextField(10);
    private final JTextField cost1xField = new JTextField(10);
    private final JTextField cost2xField = new JTextField(10);
    private final JTextField cost3xField = new JTextField(10);

    private boolean confirmed = false;
    private Discipline discipline;

    public DisciplineDialog(Frame parent, Discipline discipline) {
        super(parent, discipline == null ? "Додати дисципліну" : "Редагувати дисципліну", true);
        this.discipline = discipline;

        setLayout(new BorderLayout());
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Заповнюємо поля, якщо це редагування
        if (discipline != null) {
            nameField.setText(discipline.getName());
            contentArea.setText(discipline.getContent());
            durationField.setText(String.valueOf(discipline.getDuration()));

            // Відображаємо BigDecimal як рядок
            singleCostField.setText(discipline.getSingleCost() != null ? discipline.getSingleCost().toString() : "0");
            cost1xField.setText(discipline.getCost1x() != null ? discipline.getCost1x().toString() : "0");
            cost2xField.setText(discipline.getCost2x() != null ? discipline.getCost2x().toString() : "0");
            cost3xField.setText(discipline.getCost3x() != null ? discipline.getCost3x().toString() : "0");
        }

        panel.add(new JLabel("Назва:")); panel.add(nameField);
        panel.add(new JLabel("Зміст:")); panel.add(new JScrollPane(contentArea));
        panel.add(new JLabel("Тривалість (хв):")); panel.add(durationField);
        panel.add(new JLabel("Ціна (разова):")); panel.add(singleCostField);
        panel.add(new JLabel("Ціна (1х на тижд):")); panel.add(cost1xField);
        panel.add(new JLabel("Ціна (2х на тижд):")); panel.add(cost2xField);
        panel.add(new JLabel("Ціна (3х на тижд):")); panel.add(cost3xField);

        JButton saveBtn = new JButton("Зберегти");
        saveBtn.addActionListener(e -> {
            if (validateInput()) {
                saveData();
                confirmed = true;
                dispose();
            }
        });

        add(panel, BorderLayout.CENTER);
        add(saveBtn, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введіть назву!");
            return false;
        }
        try {
            // Перевірка цілих чисел
            Integer.parseInt(durationField.getText().trim());

            // Перевірка BigDecimal (грошей)
            new BigDecimal(singleCostField.getText().trim().replace(",", "."));
            new BigDecimal(cost1xField.getText().trim().replace(",", "."));
            new BigDecimal(cost2xField.getText().trim().replace(",", "."));
            new BigDecimal(cost3xField.getText().trim().replace(",", "."));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Перевірте правильність числових значень (використовуйте цифри та крапку)!");
            return false;
        }
        return true;
    }

    private void saveData() {
        if (discipline == null) discipline = new Discipline();

        discipline.setName(nameField.getText().trim());
        discipline.setContent(contentArea.getText().trim());
        discipline.setDuration(Integer.parseInt(durationField.getText().trim()));

        // Зберігаємо значення як BigDecimal
        discipline.setSingleCost(parseToBigDecimal(singleCostField.getText()));
        discipline.setCost1x(parseToBigDecimal(cost1xField.getText()));
        discipline.setCost2x(parseToBigDecimal(cost2xField.getText()));
        discipline.setCost3x(parseToBigDecimal(cost3xField.getText()));
    }

    /**
     * Допоміжний метод для безпечного парсингу тексту в BigDecimal
     */
    private BigDecimal parseToBigDecimal(String text) {
        if (text == null || text.trim().isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(text.trim().replace(",", "."));
    }

    public Discipline getDiscipline() { return discipline; }
    public boolean isConfirmed() { return confirmed; }
}