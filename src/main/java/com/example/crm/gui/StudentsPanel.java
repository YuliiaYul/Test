package com.example.crm.gui;

import com.example.crm.model.Student;
import com.example.crm.service.StudentService;
import com.example.crm.service.DisciplineService;
import com.example.crm.service.ExcelExportService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class StudentsPanel extends JPanel implements Searchable {

    private final StudentService studentService;
    private final DisciplineService disciplineService;
    private final ExcelExportService excelService;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    private String currentSearchQuery = "";

    private final String[] columnNames = {
            "ID", "Прізвище", "Ім'я", "По-батькові", "Телефон",
            "Дисципліни", "Викладач", "Лояльність", "Графік",
            "Дата нар.", "Представник", "Джерело", "E-mail"
    };

    public StudentsPanel(StudentService studentService,
                         DisciplineService disciplineService,
                         ExcelExportService excelService) {
        this.studentService = studentService;
        this.disciplineService = disciplineService;
        this.excelService = excelService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- ВЕРХНЯ ПАНЕЛЬ ---
        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addBtn = new JButton("Додати учня");
        JButton exportBtn = new JButton("Експорт");

        addBtn.addActionListener(e -> showEditDialog(null));
        exportBtn.addActionListener(e -> {
            try {
                excelService.exportTableToExcel(studentTable, "Повний_список_учнів.xlsx");
                JOptionPane.showMessageDialog(this, "Експорт завершено!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка: " + ex.getMessage());
            }
        });
        leftPanel.add(addBtn);
        leftPanel.add(exportBtn);

        // Права частина (Живий Пошук)
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("х");
        clearBtn.setToolTipText("Очистити пошук");

        // ДОДАЄМО ЖИВИЙ ПОШУК ЧЕРЕЗ DocumentListener
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { update(); }
            @Override
            public void removeUpdate(DocumentEvent e) { update(); }
            @Override
            public void changedUpdate(DocumentEvent e) { update(); }

            private void update() {
                performSearch(searchField.getText());
            }
        });

        clearBtn.addActionListener(e -> {
            searchField.setText(""); // Це автоматично викличе performSearch("")
        });

        rightPanel.add(new JLabel("Пошук:"));
        rightPanel.add(searchField);
        rightPanel.add(clearBtn);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // --- НАЛАШТУВАННЯ ТАБЛИЦІ ---
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        studentTable = new JTable(tableModel);
        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        studentTable.setSelectionBackground(new Color(230, 242, 255));
        studentTable.setSelectionForeground(Color.BLACK);
        studentTable.setRowHeight(25);

        // Встановлюємо кастомний рендерер для підсвічування
        studentTable.setDefaultRenderer(Object.class, new HighlightRenderer());

        studentTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { handlePopup(e); }
            @Override
            public void mouseReleased(MouseEvent e) { handlePopup(e); }
            private void handlePopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = studentTable.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        studentTable.setRowSelectionInterval(row, row);
                        showContextMenu(e.getComponent(), e.getX(), e.getY(), row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentTable);
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.trim().toLowerCase();
        refreshData();
        studentTable.repaint(); // Перемальовуємо, щоб оновити кольори клітинок
    }

    // КЛАС ДЛЯ ПІДСВІЧУВАННЯ ЗНАЙДЕНИХ ЗБІГІВ
    private class HighlightRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (!currentSearchQuery.isEmpty() && value != null &&
                    value.toString().toLowerCase().contains(currentSearchQuery)) {
                c.setBackground(new Color(255, 255, 170)); // Світло-жовтий
            } else {
                c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            }
            return c;
        }
    }

    private void showContextMenu(Component comp, int x, int y, int row) {
        JPopupMenu menu = new JPopupMenu();
        Long id = (Long) tableModel.getValueAt(row, 0);
        Student selected = studentService.getById(id);
        if (selected == null) return;

        JMenuItem edit = new JMenuItem("Редагувати");
        edit.addActionListener(e -> showEditDialog(selected));

        JMenuItem delete = new JMenuItem("Видалити");
        delete.setForeground(Color.RED);
        delete.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Видалити учня " + selected.getLastName() + "?") == JOptionPane.YES_OPTION) {
                studentService.delete(id);
                refreshData();
            }
        });

        menu.add(edit);
        menu.add(delete);
        menu.show(comp, x, y);
    }

    private void showEditDialog(Student student) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        StudentDialog dialog = new StudentDialog(parent, student, disciplineService);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            studentService.save(dialog.getStudent());
            refreshData();
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Student> students = studentService.getAll();

        // 1. Сортуємо за прізвищем перед фільтрацією
        students.sort(Comparator.comparing(Student::getLastName, Comparator.nullsFirst(String::compareToIgnoreCase)));

        for (Student s : students) {
            // 2. Створюємо масив об'єктів для рядка (це всі дані учня)
            Object[] rowData = new Object[]{
                    s.getId(),
                    s.getLastName(),
                    s.getFirstName(),
                    s.getMiddleName(),
                    s.getPhone(),
                    s.getDisciplines(),
                    s.getTeacher(),
                    s.getLoyalty(),
                    s.getPreferredSchedule(),
                    s.getBirthDate(),
                    s.getRepresentativeName(),
                    s.getLeadSource(),
                    s.getEmail()
            };

            // 3. ПЕРЕВІРКА: Якщо запит порожній АБО хоча б одне поле містить запит — додаємо рядок
            if (currentSearchQuery.isEmpty() || matchesSearch(rowData)) {
                tableModel.addRow(rowData);
            }
        }
    }

    /**
     * Допоміжний метод, який перевіряє, чи містить хоча б один елемент масиву пошуковий запит
     */
    private boolean matchesSearch(Object[] rowData) {
        for (Object cell : rowData) {
            if (cell != null && cell.toString().toLowerCase().contains(currentSearchQuery)) {
                return true; // Знайшли збіг хоча б в одній колонці
            }
        }
        return false;
    }
}