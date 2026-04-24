package com.example.crm.gui;

import com.example.crm.model.Group;
import com.example.crm.service.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.Collectors;

public class GroupsPanel extends JPanel implements Searchable {
    private final GroupService groupService;
    private final DisciplineService disciplineService;
    private final TeacherService teacherService;
    private final StudentService studentService;
    private final ExcelExportService excelService;

    private JTable groupTable;
    private DefaultTableModel tableModel;

    // Поле для збереження поточного запиту
    private String currentSearchQuery = "";

    private final String[] columnNames = {"ID", "Назва", "Дисципліна", "Викладач", "Учні", "Коментар"};

    public GroupsPanel(GroupService gs, DisciplineService ds, TeacherService ts, StudentService ss, ExcelExportService es) {
        this.groupService = gs;
        this.disciplineService = ds;
        this.teacherService = ts;
        this.studentService = ss;
        this.excelService = es;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- ВЕРХНЯ ПАНЕЛЬ (Кнопки + Живий пошук) ---
        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addBtn = new JButton("Створити групу");
        JButton exportBtn = new JButton("Експорт");

        addBtn.addActionListener(e -> showEditDialog(null));
        exportBtn.addActionListener(e -> {
            try {
                excelService.exportTableToExcel(groupTable, "Групи.xlsx");
                JOptionPane.showMessageDialog(this, "Експорт завершено!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка: " + ex.getMessage());
            }
        });
        leftPanel.add(addBtn);
        leftPanel.add(exportBtn);

        // Права частина: Пошук
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("х");
        clearBtn.setToolTipText("Очистити пошук");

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
        add(topPanel, BorderLayout.NORTH);

        // --- ТАБЛИЦЯ ---
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        groupTable = new JTable(tableModel);
        groupTable.setRowHeight(25);
        groupTable.setSelectionBackground(new Color(230, 242, 255));
        groupTable.setSelectionForeground(Color.BLACK);

        // Встановлюємо рендерер для підсвітки
        groupTable.setDefaultRenderer(Object.class, new HighlightRenderer());

        groupTable.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { handlePopup(e); }
            public void mouseReleased(MouseEvent e) { handlePopup(e); }
            private void handlePopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = groupTable.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        groupTable.setRowSelectionInterval(row, row);
                        showContextMenu(e.getComponent(), e.getX(), e.getY(), row);
                    }
                }
            }
        });

        add(new JScrollPane(groupTable), BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.trim().toLowerCase();
        refreshData();
        groupTable.repaint();
    }

    // Рендерер для підсвічування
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
        Group selected = groupService.getById(id);

        JMenuItem edit = new JMenuItem("Редагувати");
        edit.addActionListener(e -> showEditDialog(selected));

        JMenuItem delete = new JMenuItem("Видалити");
        delete.setForeground(Color.RED);
        delete.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Видалити групу?") == JOptionPane.YES_OPTION) {
                groupService.delete(id);
                refreshData();
            }
        });

        menu.add(edit); menu.add(delete);
        menu.show(comp, x, y);
    }

    private void showEditDialog(Group g) {
        GroupDialog dialog = new GroupDialog((Frame) SwingUtilities.getWindowAncestor(this), g, disciplineService, teacherService, studentService);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            groupService.save(dialog.getGroup());
            refreshData();
        }
    }

    public void refreshData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        groupService.getAll().forEach(g -> {
            String studentNames = g.getStudents().stream()
                    .map(s -> s.getLastName() + " " + s.getFirstName())
                    .collect(Collectors.joining(", "));

            Object[] rowData = new Object[]{
                    g.getId(),
                    g.getName(),
                    g.getDisciplineName(),
                    g.getTeacherName(),
                    studentNames,
                    g.getComment()
            };

            // Універсальний пошук по всіх колонках рядка
            if (currentSearchQuery.isEmpty() || matchesSearch(rowData)) {
                tableModel.addRow(rowData);
            }
        });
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