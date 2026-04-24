package com.example.crm.gui;

import com.example.crm.model.Teacher;
import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;

public class TeacherDialog extends JDialog {
    private final JTextField lastNameF = new JTextField(20);
    private final JTextField firstNameF = new JTextField(20);
    private final JTextField middleNameF = new JTextField(20);
    private JFormattedTextField birthDateF;
    private final JTextField disciplinesF = new JTextField(20);
    private final JTextField educationF = new JTextField(20);
    private final JTextField levelF = new JTextField(20);
    private final JTextField cooperationF = new JTextField(20);
    private final JTextField scheduleF = new JTextField(20);
    private final JTextField studioAddressF = new JTextField(20);

    private boolean confirmed = false;
    private Teacher teacher;

    public TeacherDialog(Frame parent, Teacher teacher) {
        super(parent, teacher == null ? "Додати викладача" : "Редагування викладача", true);
        this.teacher = teacher;

        setLayout(new BorderLayout());

        // Ініціалізація маски дати
        try {
            MaskFormatter dateMask = new MaskFormatter("##.##.####");
            dateMask.setPlaceholderCharacter('_');
            birthDateF = new JFormattedTextField(dateMask);
        } catch (Exception e) {
            birthDateF = new JFormattedTextField();
        }

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        if (teacher != null) {
            lastNameF.setText(teacher.getLastName());
            firstNameF.setText(teacher.getFirstName());
            middleNameF.setText(teacher.getMiddleName());
            birthDateF.setText(teacher.getBirthDate());
            disciplinesF.setText(teacher.getDisciplines());
            educationF.setText(teacher.getEducation());
            levelF.setText(teacher.getLevel());
            cooperationF.setText(teacher.getCooperation());
            scheduleF.setText(teacher.getSchedule());
            studioAddressF.setText(teacher.getStudioAddress());
        }

        formPanel.add(new JLabel("Прізвище:")); formPanel.add(lastNameF);
        formPanel.add(new JLabel("Ім'я:")); formPanel.add(firstNameF);
        formPanel.add(new JLabel("По-батькові:")); formPanel.add(middleNameF);
        formPanel.add(new JLabel("Дата народження:")); formPanel.add(birthDateF);
        formPanel.add(new JLabel("Дисципліни:")); formPanel.add(disciplinesF);
        formPanel.add(new JLabel("Освіта:")); formPanel.add(educationF);
        formPanel.add(new JLabel("Рівень:")); formPanel.add(levelF);
        formPanel.add(new JLabel("Співпраця:")); formPanel.add(cooperationF);
        formPanel.add(new JLabel("Графік:")); formPanel.add(scheduleF);
        formPanel.add(new JLabel("Адреса студії:")); formPanel.add(studioAddressF);

        JButton saveBtn = new JButton("Зберегти");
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
        if (lastNameF.getText().trim().isEmpty() || firstNameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Прізвище та ім'я обов'язкові!");
            return false;
        }
        return true;
    }

    private void saveData() {
        if (teacher == null) teacher = new Teacher();
        teacher.setLastName(lastNameF.getText().trim());
        teacher.setFirstName(firstNameF.getText().trim());
        teacher.setMiddleName(middleNameF.getText().trim());
        teacher.setBirthDate(birthDateF.getText().trim());
        teacher.setDisciplines(disciplinesF.getText().trim());
        teacher.setEducation(educationF.getText().trim());
        teacher.setLevel(levelF.getText().trim());
        teacher.setCooperation(cooperationF.getText().trim());
        teacher.setSchedule(scheduleF.getText().trim());
        teacher.setStudioAddress(studioAddressF.getText().trim());
    }

    public boolean isConfirmed() { return confirmed; }
    public Teacher getTeacher() { return teacher; }
}