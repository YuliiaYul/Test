package com.example.crm.gui;

import com.example.crm.model.GeneralFinance;
import com.example.crm.service.GeneralFinanceService;
import com.example.crm.service.StudentService;
import com.example.crm.service.ExcelExportService;
import com.example.crm.service.DisciplineService; // Імпорт сервісу дисциплін

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GeneralFinancePanel extends JPanel implements Searchable {
    private final GeneralFinanceService financeService;
    private final StudentService studentService;
    private final ExcelExportService excelService;
    private final DisciplineService disciplineService; // 1. Додано поле для дисциплін

    private JTable table;
    private DefaultTableModel tableModel;
    private String currentSearchQuery = "";
    private final String[] columns = {"ID", "Учень", "Сума", "Дата", "Час", "Дисципліни", "Платник", "№ Довідки", "Коментар"};

    // 2. Додано DisciplineService в конструктор
    public GeneralFinancePanel(GeneralFinanceService fs, StudentService ss, ExcelExportService es, DisciplineService ds) {
        this.financeService = fs;
        this.studentService = ss;
        this.excelService = es;
        this.disciplineService = ds; // Ініціалізація поля

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхня панель (Пошук + Кнопки)
        initTopPanel();

        // Таблиця
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setDefaultRenderer(Object.class, new HighlightRenderer());
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);
        refreshData();
    }

    private void initTopPanel() {
        JPanel top = new JPanel(new BorderLayout());

        // Ліва частина: Кнопки
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Додати платіж");
        addBtn.addActionListener(e -> {
            // 3. Отримуємо правильний parent типу Frame замість this (JPanel)
            Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
            // 4. Передаємо всі 5 необхідних параметрів
            GeneralFinanceDialog dialog = new GeneralFinanceDialog(parentFrame, null, studentService, financeService, disciplineService);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                financeService.save(dialog.getFinance());
                refreshData();
            }
        });
        left.add(addBtn);

        // Права частина: Пошук
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JTextField searchField = new JTextField(15);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
            private void update() { performSearch(searchField.getText()); }
        });

        right.add(new JLabel("Пошук:"));
        right.add(searchField);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.toLowerCase().trim();
        refreshData();
        table.repaint();
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        financeService.getAll().forEach(f -> {
            Object[] row = { f.getId(), f.getStudentName(), f.getAmount(), f.getPaymentDate(),
                    f.getPaymentTime(), f.getDisciplenes(), f.getPayerName(),
                    f.getReferenceNumber(), f.getComment() };
            if (currentSearchQuery.isEmpty() || matches(row)) {
                tableModel.addRow(row);
            }
        });
    }

    private boolean matches(Object[] row) {
        for (Object cell : row) {
            if (cell != null && cell.toString().toLowerCase().contains(currentSearchQuery)) return true;
        }
        return false;
    }

    private class HighlightRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
            if (!currentSearchQuery.isEmpty() && v != null && v.toString().toLowerCase().contains(currentSearchQuery)) {
                comp.setBackground(new Color(255, 255, 170));
            } else {
                comp.setBackground(isS ? t.getSelectionBackground() : t.getBackground());
            }
            return comp;
        }
    }
}