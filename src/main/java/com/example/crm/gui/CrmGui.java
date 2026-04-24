package com.example.crm.gui;

import com.example.crm.service.*;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class CrmGui extends JFrame {

    private final StudentService studentService;
    private final TeacherService teacherService;
    private final DisciplineService disciplineService;
    private final InventoryService inventoryService;
    private final AudienceScheduleService audienceScheduleService;
    private final GroupService groupService;
    private final ExcelExportService excelExportService;

    // ДОДАЄМО НОВИЙ СЕРВІС
    private final GeneralFinanceService generalFinanceService;

    private JTabbedPane tabbedPane;
    private JTextField searchField;

    public CrmGui(StudentService studentService,
                  TeacherService teacherService,
                  DisciplineService disciplineService,
                  InventoryService inventoryService,
                  AudienceScheduleService audienceScheduleService,
                  GroupService groupService,
                  ExcelExportService excelExportService,
                  GeneralFinanceService generalFinanceService // ДОДАЄМО В ПАРАМЕТРИ
    ) {
        // 1. Встановлюємо шрифт до створення компонентів
        setGlobalFont(new Font("SansSerif", Font.PLAIN, 14));

        this.studentService = studentService;
        this.teacherService = teacherService;
        this.disciplineService = disciplineService;
        this.inventoryService = inventoryService;
        this.audienceScheduleService = audienceScheduleService;
        this.groupService = groupService;
        this.excelExportService = excelExportService;
        this.generalFinanceService = generalFinanceService; // ІНІЦІАЛІЗУЄМО

        // 2. Налаштування вікна
        setTitle("CRM Школа - Система управління");
        setSize(1350, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 4. Ініціалізуємо глобальне поле tabbedPane
        this.tabbedPane = new JTabbedPane();

        // 5. Додаємо вкладки
        tabbedPane.addTab("Учні", new StudentsPanel(studentService, disciplineService, excelExportService));
        tabbedPane.addTab("Фінанси учнів", new StudentsFinancePanel());
        tabbedPane.addTab("Викладачі", new TeacherPanel(teacherService, excelExportService));
        tabbedPane.addTab("Фінанси викладачів", new TeacherFinancePanel());
        tabbedPane.addTab("Розклад викладачів", new TeacherSchedulePanel());

        tabbedPane.addTab("Розклад аудиторій", new AudienceSchedulePanel(
                audienceScheduleService,
                inventoryService,
                teacherService,
                disciplineService,
                studentService,
                groupService,
                excelExportService
        ));

        // ОНОВЛЕНА ВКЛАДКА: передаємо сервіси в конструктор
        tabbedPane.addTab("Загальні фінанси", new GeneralFinancePanel(
                generalFinanceService,
                studentService,
                excelExportService,
                disciplineService
        ));

        tabbedPane.addTab("Дисципліни та пакети", new DisciplinesPanel(disciplineService, excelExportService));
        tabbedPane.addTab("Групи", new GroupsPanel(groupService, disciplineService, teacherService, studentService, excelExportService));
        tabbedPane.addTab("Приміщення та інвентар", new InventoryPanel(inventoryService, excelExportService));

        // 6. Очищуємо пошук при перемиканні вкладок
        tabbedPane.addChangeListener(e -> {
            if (searchField != null) {
                searchField.setText("");
                executeSearch();
            }
        });

        // 7. Додаємо контейнер вкладок у центр
        add(this.tabbedPane, BorderLayout.CENTER);

        // Додаємо панель пошуку вгору, якщо вона вам потрібна (у вашому коді був метод, але не було виклику add)
        add(createSearchPanel(), BorderLayout.NORTH);
    }

    public void showGui() {
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setGlobalFont(Font font) {
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                UIManager.put(key, font);
            }
        }
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        searchField = new JTextField(25);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JButton searchBtn = new JButton("Знайти");
        JButton clearBtn = new JButton("Очистити");

        searchBtn.addActionListener(e -> executeSearch());
        searchField.addActionListener(e -> executeSearch());

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            executeSearch();
        });

        panel.add(new JLabel("Глобальний пошук: "));
        panel.add(searchField);
        panel.add(searchBtn);
        panel.add(clearBtn);

        return panel;
    }

    private void executeSearch() {
        if (tabbedPane == null || searchField == null) return;

        String query = searchField.getText().trim().toLowerCase();
        java.awt.Component selectedTab = tabbedPane.getSelectedComponent();

        if (selectedTab instanceof Searchable) {
            ((Searchable) selectedTab).performSearch(query);
        }
    }
}