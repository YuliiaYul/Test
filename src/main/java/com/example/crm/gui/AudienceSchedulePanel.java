package com.example.crm.gui;

import com.example.crm.model.*;
import com.example.crm.service.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AudienceSchedulePanel extends JPanel implements Searchable {

    private final AudienceScheduleService scheduleService;
    private final InventoryService inventoryService;
    private final TeacherService teacherService;
    private final DisciplineService disciplineService;
    private final StudentService studentService;
    private final GroupService groupService;
    private final ExcelExportService excelService;

    private JTable calendarTable;
    private DefaultTableModel calendarModel;
    private JLabel weekLabel;
    private LocalDate weekStart;

    // Поле для збереження поточного запиту (завжди в нижньому регістрі для зручності пошуку)
    private String currentSearchQuery = "";

    private final String[] days = {"Аудиторія", "Понеділок", "Вівторок", "Середа", "Четвер", "П'ятниця", "Субота", "Неділя"};
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public AudienceSchedulePanel(AudienceScheduleService scheduleService,
                                 InventoryService inventoryService,
                                 TeacherService teacherService,
                                 DisciplineService disciplineService,
                                 StudentService studentService,
                                 GroupService groupService,
                                 ExcelExportService excelService) {
        this.scheduleService = scheduleService;
        this.inventoryService = inventoryService;
        this.teacherService = teacherService;
        this.disciplineService = disciplineService;
        this.studentService = studentService;
        this.groupService = groupService;
        this.excelService = excelService;

        this.weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCalendarSection(), BorderLayout.CENTER);

        refreshCalendarData();
    }

    @Override
    public void performSearch(String query) {
        this.currentSearchQuery = query.trim().toLowerCase();
        refreshCalendarData();
        calendarTable.repaint(); // Обов'язково перемальовуємо для підсвітки
    }

    private JPanel createTopPanel() {
        JPanel mainTopPanel = new JPanel(new BorderLayout());
        mainTopPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // --- ЛІВА ЧАСТИНА: Кнопки дій ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addBtn = new JButton("Додати заняття");
        JButton exportBtn = new JButton("Експорт");

        addBtn.addActionListener(e -> showAddDialog(null));
        exportBtn.addActionListener(e -> {
            try {
                excelService.exportTableToExcel(calendarTable, "Розклад_" + weekStart + ".xlsx");
                JOptionPane.showMessageDialog(this, "Експорт завершено!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка експорту: " + ex.getMessage());
            }
        });
        actionPanel.add(addBtn);
        actionPanel.add(exportBtn);

        // --- ЦЕНТРАЛЬНА ЧАСТИНА: Навігація ---
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton prevBtn = new JButton("◄");
        JButton nextBtn = new JButton("►");
        JButton todayBtn = new JButton("Сьогодні");

        weekLabel = new JLabel("");
        weekLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        updateWeekLabel();

        prevBtn.addActionListener(e -> { weekStart = weekStart.minusWeeks(1); refreshView(); });
        nextBtn.addActionListener(e -> { weekStart = weekStart.plusWeeks(1); refreshView(); });
        todayBtn.addActionListener(e -> {
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            refreshView();
        });

        navPanel.add(prevBtn);
        navPanel.add(weekLabel);
        navPanel.add(nextBtn);
        navPanel.add(todayBtn);

        // --- ПРАВА ЧАСТИНА: «Живий» Пошук ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JTextField localSearchField = new JTextField(15);
        JButton clearBtn = new JButton("X");
        clearBtn.setToolTipText("Очистити пошук");

        // Слухач змін у текстовому полі (Живий пошук)
        localSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { performSearch(localSearchField.getText()); }
            public void removeUpdate(DocumentEvent e) { performSearch(localSearchField.getText()); }
            public void changedUpdate(DocumentEvent e) { performSearch(localSearchField.getText()); }
        });

        // Логіка кнопки очищення
        clearBtn.addActionListener(e -> {
            localSearchField.setText(""); // Це автоматично викличе removeUpdate -> performSearch("")
        });

        searchPanel.add(new JLabel("Пошук:"));
        searchPanel.add(localSearchField);
        searchPanel.add(clearBtn);

        mainTopPanel.add(actionPanel, BorderLayout.WEST);
        mainTopPanel.add(navPanel, BorderLayout.CENTER);
        mainTopPanel.add(searchPanel, BorderLayout.EAST);

        return mainTopPanel;
    }

    private void updateWeekLabel() {
        LocalDate weekEnd = weekStart.plusDays(6);
        weekLabel.setText(weekStart.format(dtf) + "  —  " + weekEnd.format(dtf));
    }

    private void refreshView() {
        updateWeekLabel();
        refreshCalendarData();
    }

    private JScrollPane createCalendarSection() {
        calendarModel = new DefaultTableModel(days, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        calendarTable = new JTable(calendarModel);
        calendarTable.setSelectionBackground(new Color(230, 242, 255));
        calendarTable.setSelectionForeground(Color.BLACK);
        calendarTable.setRowHeight(100);
        calendarTable.setDefaultRenderer(Object.class, new MultiLineCellRenderer());

        calendarTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = calendarTable.rowAtPoint(e.getPoint());
                int col = calendarTable.columnAtPoint(e.getPoint());
                if (row == -1) return;

                if (SwingUtilities.isLeftMouseButton(e)) {
                    int currentH = calendarTable.getRowHeight(row);
                    calendarTable.setRowHeight(row, currentH <= 100 ? 250 : 100);
                } else if (SwingUtilities.isRightMouseButton(e) && col > 0) {
                    showContextMenu(row, col, e.getPoint());
                }
            }
        });

        return new JScrollPane(calendarTable);
    }

    // Метод refreshCalendarData вже має вбудовану логіку фільтрації
    public void refreshCalendarData() {
        if (calendarModel == null) return;
        calendarModel.setRowCount(0);

        List<Inventory> allRooms = inventoryService.getAll();
        allRooms.sort(Comparator.comparing(Inventory::getAddress, Comparator.nullsFirst(String::compareToIgnoreCase))
                .thenComparing(Inventory::getRoomNumber, Comparator.nullsFirst(String::compareToIgnoreCase)));

        List<AudienceSchedule> allLessons = scheduleService.getAll();

        // Фільтрація списку занять (для відображення лише знайдених)
        if (currentSearchQuery != null && !currentSearchQuery.isEmpty()) {
            allLessons = allLessons.stream().filter(l ->
                    (l.getTeacherName() != null && l.getTeacherName().toLowerCase().contains(currentSearchQuery)) ||
                            (l.getGroupName() != null && l.getGroupName().toLowerCase().contains(currentSearchQuery)) ||
                            (l.getDiscipline() != null && l.getDiscipline().toLowerCase().contains(currentSearchQuery))
            ).collect(Collectors.toList());
        }

        for (Inventory room : allRooms) {
            Object[] row = new Object[8];
            String rNum = (room.getRoomNumber() != null) ? room.getRoomNumber().trim() : "???";
            row[0] = "Каб. " + rNum + "\n" + (room.getAddress() != null ? room.getAddress() : "");

            for (int i = 1; i < 8; i++) {
                LocalDate targetDate = weekStart.plusDays(i - 1);
                row[i] = allLessons.stream()
                        .filter(l -> l.getRoomNumber() != null && l.getLessonDate() != null)
                        .filter(l -> rNum.equalsIgnoreCase(l.getRoomNumber().trim()) && targetDate.equals(l.getLessonDate()))
                        .map(l -> String.format("%s - %s\nВикл: %s\nУчень: %s",
                                l.getLessonTime(),
                                l.getDiscipline(),
                                l.getTeacherName(),
                                l.getGroupName()))
                        .collect(Collectors.joining("\n---\n"));
            }
            calendarModel.addRow(row);
        }
    }

    private void showContextMenu(int row, int col, Point p) {
        // ... (логіка контекстного меню залишається без змін)
    }

    private void showAddDialog(AudienceSchedule lessonToEdit) {
        LessonRegistrationDialog dialog = new LessonRegistrationDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                scheduleService, inventoryService, teacherService,
                disciplineService, studentService, groupService);

        if (lessonToEdit != null) {
            dialog.setLessonData(lessonToEdit);
        }

        dialog.setVisible(true);
        refreshCalendarData();
    }

    private class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setMargin(new Insets(8, 8, 8, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            // Базовий колір фону
            if (s) {
                setBackground(t.getSelectionBackground());
            } else if (c == 0) {
                setBackground(new Color(242, 242, 242));
            } else {
                LocalDate colDate = weekStart.plusDays(c - 1);
                setBackground(colDate.equals(LocalDate.now()) ? new Color(230, 242, 255) : Color.WHITE);
            }

            String text = (v == null) ? "" : v.toString();
            setText(text);

            if (c == 0) {
                setFont(getFont().deriveFont(Font.BOLD, 14f));
                setText(getText() + "\n" + (t.getRowHeight(r) > 100 ? "  ▲" : "  ▼"));
            } else {
                setFont(getFont().deriveFont(Font.PLAIN, 13f));

                // --- ПІДСВІТКА ПОШУКУ ---
                // Якщо в клітинці є збіг із запитом, фарбуємо її в жовтий (але не першу колонку)
                if (!currentSearchQuery.isEmpty() && text.toLowerCase().contains(currentSearchQuery)) {
                    setBackground(new Color(255, 255, 170)); // Ніжно-жовтий
                }
            }
            return this;
        }
    }
}