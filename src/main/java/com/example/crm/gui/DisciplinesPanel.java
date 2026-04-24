package com.example.crm.gui;

import com.example.crm.model.Discipline;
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

public class DisciplinesPanel extends JPanel implements Searchable {

    private final DisciplineService disciplineService;
    private final ExcelExportService excelService;
    private JTable disciplineTable;
    private DefaultTableModel tableModel;

    // Поле для збереження поточного запиту
    private String currentSearchQuery = "";

    private final String[] columnNames = {
            "ID", "Назва", "Зміст", "Хв", "Разово", "1х/тижд", "2х/тижд", "3х/тижд"
    };

    public DisciplinesPanel(DisciplineService disciplineService, ExcelExportService excelService) {
        this.disciplineService = disciplineService;
        this.excelService = excelService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- ВЕРХНЯ ПАНЕЛЬ (Дії + Живий пошук) ---
        JPanel topPanel = new JPanel(new BorderLayout());

        // Ліва частина: Кнопки
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addBtn = new JButton("Додати дисципліну");
        JButton exportBtn = new JButton("Експорт");

        addBtn.addActionListener(e -> showEditDialog(null));
        exportBtn.addActionListener(e -> {
            try {
                excelService.exportTableToExcel(disciplineTable, "Дисципліни.xlsx");
                JOptionPane.showMessageDialog(this, "Експорт успішний!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка експорту: " + ex.getMessage());
            }
        });
        leftPanel.add(addBtn);
        leftPanel.add(exportBtn);

        // Права частина: Пошук
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("х");
        clearBtn.setToolTipText("Очистити пошук");

        // DocumentListener для миттєвого пошуку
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
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        disciplineTable = new JTable(tableModel);
        disciplineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        disciplineTable.setSelectionBackground(new Color(230, 242, 255));
        disciplineTable.setSelectionForeground(Color.BLACK);
        disciplineTable.setRowHeight(25);

        // Додаємо рендерер для підсвічування знайденого тексту
        disciplineTable.setDefaultRenderer(Object.class, new HighlightRenderer());

        disciplineTable.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { handlePopup(e); }
            @Override public void mouseReleased(MouseEvent e) { handlePopup(e); }
            private void handlePopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = disciplineTable.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        disciplineTable.setRowSelectionInterval(row, row);
                        showContextMenu(e.getComponent(), e.getX(), e.getY(), row);
                    }
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(disciplineTable), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.trim().toLowerCase();
        refreshData();
        disciplineTable.repaint(); // Оновлюємо підсвітку
    }

    // Рендерер для жовтого фону знайдених результатів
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

        Discipline selected = disciplineService.getAll().stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (selected == null) return;

        JMenuItem edit = new JMenuItem("Редагувати");
        edit.addActionListener(e -> showEditDialog(selected));

        JMenuItem delete = new JMenuItem("Видалити");
        delete.setForeground(Color.RED);
        delete.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Видалити " + selected.getName() + "?") == JOptionPane.YES_OPTION) {
                disciplineService.delete(id);
                refreshData();
            }
        });

        menu.add(edit);
        menu.add(delete);
        menu.show(comp, x, y);
    }

    private void showEditDialog(Discipline discipline) {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        DisciplineDialog dialog = new DisciplineDialog(parentFrame, discipline);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            disciplineService.save(dialog.getDiscipline());
            refreshData();
        }
    }

    public void refreshData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        List<Discipline> list = disciplineService.getAll();

        // Сортуємо за назвою
        list.sort(Comparator.comparing(Discipline::getName, Comparator.nullsFirst(String::compareToIgnoreCase)));

        for (Discipline d : list) {
            Object[] rowData = new Object[]{
                    d.getId(), d.getName(), d.getContent(), d.getDuration(),
                    d.getSingleCost(), d.getCost1x(), d.getCost2x(), d.getCost3x()
            };

            // Перевірка по всіх полях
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