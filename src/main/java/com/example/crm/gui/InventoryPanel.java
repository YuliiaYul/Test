package com.example.crm.gui;

import com.example.crm.model.Inventory;
import com.example.crm.service.InventoryService;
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

public class InventoryPanel extends JPanel implements Searchable {

    private final InventoryService inventoryService;
    private final ExcelExportService excelService;
    private JTable inventoryTable;
    private DefaultTableModel tableModel;

    // Поле для збереження поточного запиту пошуку
    private String currentSearchQuery = "";

    private final String[] columns = {"ID", "Адреса", "Ауд.", "Інв. №", "Найменування", "Серія/№", "Коментар"};

    public InventoryPanel(InventoryService inventoryService, ExcelExportService excelService) {
        this.inventoryService = inventoryService;
        this.excelService = excelService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- ВЕРХНЯ ПАНЕЛЬ (Дії + Живий пошук) ---
        JPanel topPanel = new JPanel(new BorderLayout());

        // Ліва частина
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addBtn = new JButton("Додати інвентар/приміщення");
        JButton exportBtn = new JButton("Експорт");

        addBtn.addActionListener(e -> showEditDialog(null));
        exportBtn.addActionListener(e -> {
            try {
                excelService.exportTableToExcel(inventoryTable, "Інвентар.xlsx");
                JOptionPane.showMessageDialog(this, "Експорт завершено!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка: " + ex.getMessage());
            }
        });
        leftPanel.add(addBtn);
        leftPanel.add(exportBtn);

        // Права частина (Пошук)
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("х");
        clearBtn.setToolTipText("Очистити пошук");

        // DocumentListener для миттєвого відгуку на введення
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
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        inventoryTable = new JTable(tableModel);
        inventoryTable.setSelectionBackground(new Color(230, 242, 255));
        inventoryTable.setSelectionForeground(Color.BLACK);
        inventoryTable.setRowHeight(25);

        // Встановлюємо рендерер для підсвітки знайденого
        inventoryTable.setDefaultRenderer(Object.class, new HighlightRenderer());

        inventoryTable.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { handlePopup(e); }
            @Override public void mouseReleased(MouseEvent e) { handlePopup(e); }
            private void handlePopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = inventoryTable.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        inventoryTable.setRowSelectionInterval(row, row);
                        showContextMenu(e.getComponent(), e.getX(), e.getY(), row);
                    }
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        refreshTableData();
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.trim().toLowerCase();
        refreshTableData();
        inventoryTable.repaint(); // Оновлюємо кольори
    }

    // Рендерер для виділення знайдених клітинок кольором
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
        Inventory selected = inventoryService.getById(id);

        if (selected == null) return;

        JMenuItem edit = new JMenuItem("Редагувати");
        edit.addActionListener(e -> showEditDialog(selected));

        JMenuItem delete = new JMenuItem("Видалити");
        delete.setForeground(Color.RED);
        delete.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Видалити позицію '" + selected.getName() + "'?") == JOptionPane.YES_OPTION) {
                inventoryService.delete(id);
                refreshTableData();
            }
        });

        menu.add(edit);
        menu.add(delete);
        menu.show(comp, x, y);
    }

    private void showEditDialog(Inventory inventory) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        InventoryDialog dialog = new InventoryDialog(parent, inventory);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            inventoryService.save(dialog.getInventory());
            refreshTableData();
        }
    }

    public void refreshTableData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        List<Inventory> items = inventoryService.getAll();

        // Сортування
        items.sort(Comparator.comparing(Inventory::getAddress, Comparator.nullsFirst(String::compareToIgnoreCase))
                .thenComparing(Inventory::getRoomNumber, Comparator.nullsFirst(String::compareToIgnoreCase)));

        for (Inventory i : items) {
            Object[] rowData = new Object[]{
                    i.getId(), i.getAddress(), i.getRoomNumber(),
                    i.getInventoryNumber(), i.getName(), i.getSerialNumber(), i.getComment()
            };

            // Перевірка по всіх полях рядка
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