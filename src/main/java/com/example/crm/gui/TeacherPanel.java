package com.example.crm.gui;

import com.example.crm.model.Teacher;
import com.example.crm.service.TeacherService;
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

public class TeacherPanel extends JPanel implements Searchable {

    private final TeacherService teacherService;
    private final ExcelExportService excelService;
    private JTable teacherTable;
    private DefaultTableModel tableModel;

    // Поле для збереження поточного запиту пошуку
    private String currentSearchQuery = "";

    private final String[] columnNames = {
            "ID", "Прізвище", "Імʼя", "По-батькові", "Дата народж.",
            "Дисципліни", "Освіта", "Рівень", "Співпраця", "Графік", "Адреса"
    };

    public TeacherPanel(TeacherService teacherService, ExcelExportService excelService) {
        this.teacherService = teacherService;
        this.excelService = excelService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- ВЕРХНЯ ПАНЕЛЬ (Кнопки + Пошук) ---
        JPanel topPanel = new JPanel(new BorderLayout());

        // Ліва частина: Дії
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addBtn = new JButton("Додати викладача");
        JButton exportBtn = new JButton("Експорт");

        addBtn.addActionListener(e -> showEditDialog(null));
        exportBtn.addActionListener(e -> {
            try {
                excelService.exportTableToExcel(teacherTable, "Викладачі.xlsx");
                JOptionPane.showMessageDialog(this, "Експорт завершено!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка: " + ex.getMessage());
            }
        });
        leftPanel.add(addBtn);
        leftPanel.add(exportBtn);

        // Права частина: Живий пошук
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("х");
        clearBtn.setToolTipText("Очистити пошук");

        // Слухач для автоматичного пошуку при введенні
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
            private void update() { performSearch(searchField.getText()); }
        });

        clearBtn.addActionListener(e -> searchField.setText(""));

        rightPanel.add(new JLabel("Пошук:"));
        rightPanel.add(searchField);
        rightPanel.add(clearBtn);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // --- ТАБЛИЦЯ ---
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        teacherTable = new JTable(tableModel);
        teacherTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        teacherTable.setSelectionBackground(new Color(230, 242, 255));
        teacherTable.setSelectionForeground(Color.BLACK);
        teacherTable.setRowHeight(25);

        // Рендерер для підсвічування результатів пошуку
        teacherTable.setDefaultRenderer(Object.class, new HighlightRenderer());

        for (int i = 0; i < columnNames.length; i++) {
            teacherTable.getColumnModel().getColumn(i).setPreferredWidth(120);
        }

        teacherTable.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { handlePopup(e); }
            @Override public void mouseReleased(MouseEvent e) { handlePopup(e); }
            private void handlePopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = teacherTable.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        teacherTable.setRowSelectionInterval(row, row);
                        showContextMenu(e.getComponent(), e.getX(), e.getY(), row);
                    }
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(teacherTable), BorderLayout.CENTER);

        refreshTableData();
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.trim().toLowerCase();
        refreshTableData();
        teacherTable.repaint();
    }

    // Рендерер для жовтої підсвітки знайденого тексту
    private class HighlightRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!currentSearchQuery.isEmpty() && value != null &&
                    value.toString().toLowerCase().contains(currentSearchQuery)) {
                c.setBackground(new Color(255, 255, 170));
            } else {
                c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            }
            return c;
        }
    }

    private void showContextMenu(Component comp, int x, int y, int row) {
        JPopupMenu menu = new JPopupMenu();
        Long id = (Long) tableModel.getValueAt(row, 0);
        Teacher selected = teacherService.getById(id);

        JMenuItem edit = new JMenuItem("Редагувати");
        edit.addActionListener(e -> showEditDialog(selected));

        JMenuItem delete = new JMenuItem("Видалити");
        delete.setForeground(Color.RED);
        delete.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Видалити викладача " + selected.getLastName() + "?") == JOptionPane.YES_OPTION) {
                teacherService.delete(id);
                refreshTableData();
            }
        });

        menu.add(edit);
        menu.add(delete);
        menu.show(comp, x, y);
    }

    private void showEditDialog(Teacher teacher) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        TeacherDialog dialog = new TeacherDialog(parent, teacher);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            teacherService.save(dialog.getTeacher());
            refreshTableData();
        }
    }

    public void refreshTableData() {
        tableModel.setRowCount(0);
        List<Teacher> teachers = teacherService.getAll();

        // Сортування за прізвищем за замовчуванням
        teachers.sort(Comparator.comparing(Teacher::getLastName, Comparator.nullsFirst(String::compareToIgnoreCase)));

        for (Teacher t : teachers) {
            Object[] rowData = new Object[]{
                    t.getId(), t.getLastName(), t.getFirstName(), t.getMiddleName(),
                    t.getBirthDate(), t.getDisciplines(), t.getEducation(),
                    t.getLevel(), t.getCooperation(), t.getSchedule(), t.getStudioAddress()
            };

            // Універсальний пошук по всіх колонках рядка
            if (currentSearchQuery.isEmpty() || matchesSearch(rowData)) {
                tableModel.addRow(rowData);
            }
        }
    }

    private boolean matchesSearch(Object[] rowData) {
        for (Object cell : rowData) {
            if (cell != null && cell.toString().toLowerCase().contains(currentSearchQuery)) {
                return true;
            }
        }
        return false;
    }
}