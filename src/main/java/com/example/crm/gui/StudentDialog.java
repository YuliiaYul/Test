package com.example.crm.gui;

import com.example.crm.model.Discipline;
import com.example.crm.model.Student;
import com.example.crm.service.DisciplineService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StudentDialog extends JDialog {
    private final JTextField lastNameF = new JTextField(20);
    private final JTextField firstNameF = new JTextField(20);
    private final JTextField phoneF = new JTextField(20);

    // Поле, де буде накопичуватися список обраних дисциплін
    private final JTextField selectedDisciplinesF = new JTextField(20);
    private JComboBox<String> disciplineCombo;

    private final JTextField teacherF = new JTextField(20);
    private final JTextField loyaltyF = new JTextField(20);

    private boolean confirmed = false;
    private Student student;

    public StudentDialog(Frame parent, Student student, DisciplineService disciplineService) {
        super(parent, student == null ? "Додати учня" : "Редагування учня", true);
        this.student = student;

        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Налаштовуємо випадаючий список дисциплін
        List<String> allDisciplineNames = disciplineService.getAll().stream()
                .map(Discipline::getName)
                .toList();
        disciplineCombo = new JComboBox<>(allDisciplineNames.toArray(new String[0]));

        // 2. Кнопка для додавання дисципліни в рядок
        JButton addDisciplineBtn = new JButton("+ Додати");
        addDisciplineBtn.addActionListener(e -> {
            String selected = (String) disciplineCombo.getSelectedItem();
            String currentText = selectedDisciplinesF.getText().trim();

            if (selected != null) {
                if (currentText.isEmpty()) {
                    selectedDisciplinesF.setText(selected);
                } else if (!currentText.contains(selected)) { // Перевірка на дублікати
                    selectedDisciplinesF.setText(currentText + ", " + selected);
                }
            }
        });

        // 3. Кнопка для очищення списку
        JButton clearBtn = new JButton("Очистити");
        clearBtn.addActionListener(e -> selectedDisciplinesF.setText(""));

        // Панель для вибору дисциплін (Combo + Button)
        JPanel disciplineChoicePanel = new JPanel(new BorderLayout(5, 0));
        disciplineChoicePanel.add(disciplineCombo, BorderLayout.CENTER);
        disciplineChoicePanel.add(addDisciplineBtn, BorderLayout.EAST);

        if (student != null) {
            lastNameF.setText(student.getLastName());
            firstNameF.setText(student.getFirstName());
            phoneF.setText(student.getPhone());
            selectedDisciplinesF.setText(student.getDisciplines());
            teacherF.setText(student.getTeacher());
            loyaltyF.setText(student.getLoyalty());
        }

        formPanel.add(new JLabel("Прізвище:")); formPanel.add(lastNameF);
        formPanel.add(new JLabel("Ім'я:")); formPanel.add(firstNameF);
        formPanel.add(new JLabel("Телефон:")); formPanel.add(phoneF);

        formPanel.add(new JLabel("Оберіть дисципліну:")); formPanel.add(disciplineChoicePanel);
        formPanel.add(new JLabel("Обрані дисципліни:")); formPanel.add(selectedDisciplinesF);
        formPanel.add(new JLabel("")); formPanel.add(clearBtn); // Порожня мітка для вирівнювання кнопки

        formPanel.add(new JLabel("Викладач:")); formPanel.add(teacherF);
        formPanel.add(new JLabel("Лояльність:")); formPanel.add(loyaltyF);

        // Кнопка збереження
        JButton saveBtn = new JButton("Зберегти");
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.addActionListener(e -> {
            saveData();
            confirmed = true;
            dispose();
        });

        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(saveBtn, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private void saveData() {
        if (student == null) student = new Student();
        student.setLastName(lastNameF.getText().trim());
        student.setFirstName(firstNameF.getText().trim());
        student.setPhone(phoneF.getText().trim());
        student.setDisciplines(selectedDisciplinesF.getText().trim()); // Зберігаємо наш накопичений рядок
        student.setTeacher(teacherF.getText().trim());
        student.setLoyalty(loyaltyF.getText().trim());
    }

    public boolean isConfirmed() { return confirmed; }
    public Student getStudent() { return student; }
}