package com.example.crm.gui;

import com.example.crm.model.*;
import com.example.crm.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GroupDialog extends JDialog {
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<Discipline> disciplineCombo = new JComboBox<>();
    private final JComboBox<String> teacherCombo = new JComboBox<>();
    private final JComboBox<Student> studentPickerCombo = new JComboBox<>();
    private final JTextArea commentArea = new JTextArea(3, 20);

    private final DefaultListModel<Student> selectedStudentsModel = new DefaultListModel<>();
    private final JList<Student> selectedStudentsList = new JList<>(selectedStudentsModel);

    private boolean confirmed = false;
    private Group group;

    public GroupDialog(Frame parent, Group group, DisciplineService ds, TeacherService ts, StudentService ss) {
        super(parent, group == null ? "Додати групу" : "Редагувати групу", true);
        this.group = group;

        setLayout(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Заповнення комбобоксів
        ds.getAll().forEach(disciplineCombo::addItem);
        disciplineCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Discipline) setText(((Discipline) v).getContent());
                return this;
            }
        });

        ts.getAll().forEach(t -> teacherCombo.addItem(t.getLastName() + " " + t.getFirstName()));

        ss.getAll().forEach(studentPickerCombo::addItem);
        studentPickerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Student) {
                    Student st = (Student) v;
                    setText(st.getLastName() + " " + st.getFirstName());
                }
                return this;
            }
        });

        // Побудова форми
        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Назва групи:"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Дисципліна:"), gbc);
        gbc.gridx = 1; form.add(disciplineCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Викладач:"), gbc);
        gbc.gridx = 1; form.add(teacherCombo, gbc);

        // Секція учнів
        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Додати учня:"), gbc);
        JPanel addStudentPanel = new JPanel(new BorderLayout(5, 0));
        addStudentPanel.add(studentPickerCombo, BorderLayout.CENTER);
        JButton addBtn = new JButton("+");
        addBtn.addActionListener(e -> {
            Student s = (Student) studentPickerCombo.getSelectedItem();
            if (s != null && !selectedStudentsModel.contains(s)) selectedStudentsModel.addElement(s);
        });
        addStudentPanel.add(addBtn, BorderLayout.EAST);
        gbc.gridx = 1; form.add(addStudentPanel, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        selectedStudentsList.setVisibleRowCount(5);
        form.add(new JScrollPane(selectedStudentsList), gbc);

        JButton removeBtn = new JButton("Видалити обраного учня");
        removeBtn.addActionListener(e -> {
            int idx = selectedStudentsList.getSelectedIndex();
            if (idx != -1) selectedStudentsModel.remove(idx);
        });
        gbc.gridy = 5; form.add(removeBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 6; form.add(new JLabel("Коментар:"), gbc);
        gbc.gridx = 1; form.add(new JScrollPane(commentArea), gbc);

        // Дані при редагуванні
        if (group != null) {
            nameField.setText(group.getName());
            teacherCombo.setSelectedItem(group.getTeacherName());
            commentArea.setText(group.getComment());
            group.getStudents().forEach(selectedStudentsModel::addElement);
            for (int i=0; i<disciplineCombo.getItemCount(); i++) {
                if (disciplineCombo.getItemAt(i).getContent().equals(group.getDisciplineName())) {
                    disciplineCombo.setSelectedIndex(i); break;
                }
            }
        }

        JButton saveBtn = new JButton("Зберегти");
        saveBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введіть назву!"); return;
            }
            saveData();
            confirmed = true;
            dispose();
        });

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(saveBtn, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    private void saveData() {
        if (group == null) group = new Group();
        group.setName(nameField.getText().trim());
        group.setTeacherName((String) teacherCombo.getSelectedItem());
        Discipline d = (Discipline) disciplineCombo.getSelectedItem();
        group.setDisciplineName(d != null ? d.getContent() : "");
        group.setComment(commentArea.getText().trim());

        List<Student> students = new ArrayList<>();
        for (int i = 0; i < selectedStudentsModel.size(); i++) students.add(selectedStudentsModel.get(i));
        group.setStudents(students);
    }

    public boolean isConfirmed() { return confirmed; }
    public Group getGroup() { return group; }
}